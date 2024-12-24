package client.scenesBackend;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class EditCollectionBackend {

    private ServerUtils server;
    private CollectionMetadata currentCollectionMD;
    private ObservableList<CollectionMetadata> collectionMD;

    @Inject
    public EditCollectionBackend(ServerUtils server){
        this.server = server;
    }

    public void setCollections(ObservableList<CollectionMetadata> collectionMD) {
        this.collectionMD = FXCollections.observableArrayList(collectionMD);
    }

    public ObservableList<CollectionMetadata> getCollections() {
        return collectionMD;
    }


    /**
     * Looks if the server is available, if a collection already exists, or if it is to be created.
     * Additional options:
     * - Default server name of a collection (http://whathaveyou.idk/default) is reserved.
     * @param url url of the
     * @return status to display
     */
    public String collectionStatusHandler(String url){
        // to be implemented
        return "";
    }
}
