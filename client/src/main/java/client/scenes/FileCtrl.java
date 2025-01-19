package client.scenes;

import client.scenesBackend.FileCtrlBackend;
import com.google.inject.Inject;

/**
 * Artificial class made for injections to work.
 */
public class FileCtrl {
    FileCtrlBackend backend;

    @Inject
    public FileCtrl(FileCtrlBackend backend){
        this.backend = backend;
    }
}
