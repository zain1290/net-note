package client.utils;

import commons.Note;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class Selector {

    private List<Note> selectedNotes = new ArrayList<>();
    private List<Note> allNotes = new ArrayList<>();

    /**
     * Updates the local lists of all notes.
     * It is advised include this method after every
     * change to database.
     * @param notes
     */
    public void sync(List<Note> notes){
        allNotes = notes;
    }

    public void select(Note note){
        selectedNotes.add(note);

    }
    public void deselect(Note note){
        selectedNotes.remove(note);
    }

    public void selectAll(){
        selectedNotes.clear();
        selectedNotes.addAll(allNotes);
    }

    public void deselectAll(){
        selectedNotes.clear();
    }


    public List<Note> getBatch(){
        return selectedNotes;
    }

    public Note getOne(){
        return selectedNotes.getFirst();
    }

    public List<Note> testGetAllNotes(){
        return allNotes;
    }

    public void deleteSelected(){
        allNotes.removeAll(selectedNotes);
        selectedNotes.clear();
    }

    public void replaceNote(Note note, Note newNote){
        allNotes.set(allNotes.indexOf(note), newNote);
        selectedNotes.clear();
    }

    public void addNote(Note note){
        allNotes.add(note);
    }


}

