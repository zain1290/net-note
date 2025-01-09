package client.scenesBackend;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.springframework.web.server.ResponseStatusException;

public class EditCollectionBackend {

    private ServerUtils server;
    private CollectionMetadata currentCollectionMD;
    private int currentIndex;
    private ObservableList<CollectionMetadata> collectionMD;
    private ObservableList<CollectionMetadata> unsavedMD;

    //// CONSTRUCTORS

    @Inject
    public EditCollectionBackend(ServerUtils server){
        this.server = server;
        this.unsavedMD = FXCollections.observableArrayList();
    }

    //// GETTERS - SETTERS

    public void setCollections(ObservableList<CollectionMetadata> collectionMD) {
        this.collectionMD = FXCollections.observableArrayList(collectionMD);
    }

    public ObservableList<CollectionMetadata> getCollections() {
        return collectionMD;
    }

    public CollectionMetadata getCurrentCollectionMD() {
        return currentCollectionMD;
    }

    public void setCurrentCollectionMD(CollectionMetadata currentCollectionMD) {
        this.currentCollectionMD = currentCollectionMD;
    }

    public ObservableList<CollectionMetadata> getAllCollections(){
        ObservableList<CollectionMetadata> all = FXCollections.observableArrayList(collectionMD);
        all.addAll(unsavedMD);
        return all;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public void setCurrentIndex(int currentIndex) {
        this.currentIndex = currentIndex;
    }



    //// FINDER METHODS

    /**
     * Looks if a collection exists. Searches in both saved and unsaved collections.
     * Useful for tryUntilSuccess, and selection of the method.
     * @param name local title of the collection
     * @return position where found, or -1 if not found
     */
    public int existsByLocalName(String name){
        ObservableList<CollectionMetadata> all = getAllCollections();
        for(int i=0; i<all.size(); i++)
            if(all.get(i).getLocalName().equals(name))
                return i;
        return -1;
    }

    /**
     * Looks if a collection exists, skipping a specified index (usually current collection index).
     * Searches in both saved and unsaved collections.
     * Useful for seeing if changing collection will actually work.
     * @param name local title of the collection
     * @param index index of collection to ignore
     * @return position where found, or -1 if not found
     */
    public int existsByLocalName(String name, int index){
        ObservableList<CollectionMetadata> all = getAllCollections();
        for(int i=0; i<all.size(); i++)
            if(all.get(i).getLocalName().equals(name) && i!=index)
                return i;
        return -1;
    }

    /**
     * Looks if a collection exists (by URL), skipping a specified index (usually current collection index).
     * Searches only in saved collections.
     * Useful for a quick check if there's a collection pointing to the same server.
     * @param host host server
     * @param serverName server name of the collection
     * @param index index to skip (doesn't matter if out of bounds of "stable" list)
     * @return the index if the URL exists, -1 otherwise
     */
    public int existsByURL(String host, String serverName, int index){
        ObservableList<CollectionMetadata> all = getCollections();
        for(int i=0; i<all.size(); i++)
            if(all.get(i).getServerName().equals(serverName) &&
                all.get(i).getServerAddress().equals(host) && i!=index)
                return i;
        return -1;
    }


    //// "BUTTON" METHODS

    /**
     * Adds a new untitled, unconnected collection. At creation, it is considered "unstable".
     */
    public void addCollection(){
        CollectionMetadata newCollection = new CollectionMetadata("Untitled Collection", "", "");
        if(existsByLocalName("Untitled Collection")!=-1)
            tryAddingUntilSuccess();
        else{
            unsavedMD.add(newCollection);
        }

    }

    /**
     * Saves the collection with given metadata. After successful save, it will be considered "stable".
     * @param title local title of the collection
     * @param host host address of the collection
     * @param serverName server name of the collection
     */
    public void saveCollection(String title, String host, String serverName){

        if(currentIndex >= 0){
            CollectionMetadata newCollection = new CollectionMetadata(title, host, serverName);
            if(newCollection.getServerName().equals(currentCollectionMD.getServerName()) &&
                    newCollection.getServerAddress().equals(currentCollectionMD.getServerAddress()) &&
                    currentIndex<collectionMD.size()){
            }
            else{
                server.addCollection(newCollection);
            }

            if(currentIndex < collectionMD.size())
                collectionMD.set(currentIndex, newCollection);
            else{
                unsavedMD.remove(currentIndex-collectionMD.size());
                collectionMD.add(newCollection);
            }
        }
    }

    /**
     * If we simply want to connect to an existing collection, this method is used.
     * It just updates the list of collections, without saving changes to the server
     * @param title Local title of the collection
     * @param host Host address of the collection
     * @param serverName Server title of the collection
     */
    public void includeCollection(String title, String host, String serverName) {
        if(currentIndex>=0){
            CollectionMetadata newCollection = new CollectionMetadata(title, host, serverName);
            if(currentIndex < collectionMD.size())
                collectionMD.set(currentIndex, newCollection);
            else{
                unsavedMD.remove(currentIndex-collectionMD.size());
                collectionMD.add(newCollection);
            }
        }
    }

    /**
     * Deletes the current collections.
     */
    public void deleteCollection() {
        if(currentIndex >=0){
            if(currentIndex < collectionMD.size())
                collectionMD.remove(currentIndex);
            else
                unsavedMD.remove(currentIndex-collectionMD.size());
        }
    }

    /**
     * Makes the current collection default.
     */
    public void makeDefault() {
        int index = currentIndex;
        for(int i=0; i<collectionMD.size(); i++){
            CollectionMetadata newMD = collectionMD.get(i);
            newMD.setDefault(i == index);
            collectionMD.set(i, newMD);
        }
    }

    //// ENABLE BUTTONS METHODS

    /**
     * Decides if "Make Default" button should be enabled.
     * If the collection is "stable" (has been saved successfully at least once).
     * @param localTitle current (might be changed!) title of the note
     * @param host host of the note
     * @param serverName server name of the note
     * @return true if button should be enabled, false otherwise
     */
    public boolean enableMKDF(String localTitle, String host, String serverName) {
        return currentIndex<collectionMD.size() && currentIndex>=0;
    }

    /**
     * Decides whether "Save Button" should be changed.
     * @param localTitle current (might be changed!) title of the note
     * @param host host of the note
     * @param serverName server name of the note
     * @return true if button should be enabled, false otherwise
     */
    public boolean enableSave(String localTitle, String host, String serverName) {
        if(currentIndex < 0)
            return false;
        if(host.isEmpty() || serverName.isEmpty())
            return false;
        if(!host.matches("^((http|https):\\/\\/){0,1}\\w+(\\.\\w+)*(:[0-9]+)?\\/?((\\/[.\\w]*)*)(\\/)$"))
            return false;
        CollectionMetadata temp = new CollectionMetadata(localTitle, host, serverName);
        temp.setDefault(currentCollectionMD.isDefault());
        if(temp.equals(currentCollectionMD))
            return true;
        if(existsByLocalName(localTitle, currentIndex)!=-1)
            return false;
        if(temp.getServerAddress().equals(currentCollectionMD.getServerAddress())
                && temp.getServerName().equals(currentCollectionMD.getServerName()))
            return true;
        if(serverName.equalsIgnoreCase("default"))
            return false;
        if(existsByURL(host, serverName, currentIndex)!=-1)
            return false;
        try{
            server.checkCollection(temp);
            return true;
        }
        catch (ResponseStatusException e){
            if(e.getStatusCode().value()==404)
                return false;
            return false;
        }
        catch (Exception e) {
            return false;
        }

    }

    /**
     * Decides whether "Exit Button" should be changed.
     * @param localTitle current (might be changed!) title of the note
     * @param host host of the note
     * @param serverName server name of the note
     * @return true if button should be enabled, false otherwise
     */
    public boolean enableExit(String localTitle, String host, String serverName) {
        return enableSave(localTitle, host, serverName) || currentIndex<0;
    }

    /**
     * Decides if the warning of unsaved changes should be given to a user upon exiting.
     * @return true if warning is deemed necessary, false otherwise
     */
    public int warningExit(){
        if(!unsavedMD.isEmpty())
            return 0;
        return 1;
    }

    //// REFRESH

    /**
     * Refreshes the internal state of the controller.
     */
    public void refresh(){
        currentIndex = -1;
        currentCollectionMD = null;
    }

    //// TRY UNTIL SUCCESS

    /**
     * Tries adding a new collection by different names, until it succeeds.
     */
    public void tryAddingUntilSuccess(){
        int iter = 1;
        while(true){
            CollectionMetadata newCollection = new CollectionMetadata("Untitled Collection-"+iter, "", "");
            if(existsByLocalName("Untitled Collection-"+iter)==-1){
                unsavedMD.add(newCollection);
                break;
            }
            iter++;
        }
    }

    //// MISC


    /**
     * Looks if the server is available, if a collection already exists, or if it is to be created.
     * Additional options:
     * - Default server name of a collection (http://whathaveyou.idk/default) is reserved.
     * - A collection with such local name already exists in the client.
     *
     * @param localTitle title of the note
     * @param host       url of the host
     * @param serverName server name of the collection
     * @return status to display
     */
    public String collectionStatusHandler(String localTitle, String host, String serverName){
        if(currentIndex < 0)
            return "No collection is selected";
        CollectionMetadata temp = new CollectionMetadata(localTitle, host, serverName);
        temp.setDefault(currentCollectionMD.isDefault());
        if(temp.equals(currentCollectionMD))
            return "";
        if(host.isEmpty() || serverName.isEmpty())
            return "Illegal address";
        if(!host.matches("^((http|https):\\/\\/){0,1}\\w+(\\.\\w+)*(:[0-9]+)?\\/?((\\/[.\\w]*)*)(\\/)$"))
            return "Illegal address";
        if(existsByLocalName(localTitle, currentIndex)!=-1)
            return "Collection with this local title already exists";
        if(temp.getServerAddress().equals(currentCollectionMD.getServerAddress())
            && temp.getServerName().equals(currentCollectionMD.getServerName()))
            return "";
        if(existsByURL(host, serverName, currentIndex)!=-1)
            return "You have a collection pointing at the same URL";
        if(serverName.equalsIgnoreCase("default"))
            return "Server name \"default\" is reserved";
        try{
            if(server.checkCollection(new CollectionMetadata(localTitle, host, serverName)))
                return "Collection already exists";
            else
                return "Collection will be created";
        }
        catch (ResponseStatusException e){
            if(e.getStatusCode().value()==404)
                return "Server not reachable";
            return "Unknown error";
        } catch (Exception e) {
            return "Illegal address";
        }
    }



}
