package client.scenesBackend;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.CollectionMetadata;
import commons.Note;

public class AddNoteBackend {

    private ServerUtils server;
    private CollectionMetadata addCollection;

    @Inject
    public AddNoteBackend(ServerUtils server){
        this.server = server;
    }

    public void setCollection(CollectionMetadata collection){
        this.addCollection = collection;
    }

    public void addNote(String title){
        server.addNote(new Note(title),addCollection);
    }






}
