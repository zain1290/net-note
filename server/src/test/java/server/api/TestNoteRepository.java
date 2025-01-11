package server.api;

import commons.Note;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class TestNoteRepository implements NoteRepository {

    public List<Note> notes = new ArrayList<>();
    public List<String> actions = new ArrayList<>();
    public long nextId = 0;

    private void call(String name) {
        actions.add(name);
    }

    @Override
    public boolean existsByNameAndCollectionName(String name, String collectionName) {
        call("existsByNameAndCollectionName");
        for (Note note : notes) {
            if (note.getName().equals(name) && note.getCollectionName().equals(collectionName)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<Note> findByName(String name) {
        return Optional.empty();
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends Note> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<Note> notes) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public Note getOne(Long aLong) {
        return null;
    }

    @Override
    public Note getById(Long aLong) {
        return null;
    }

    @Override
    public Note getReferenceById(Long aLong) {
        return null;
    }

    @Override
    public <S extends Note> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends Note> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends Note> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends Note> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends Note> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends Note, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public Note saveAndFlush(Note note) {
        call("save");
        if (notes.contains(note)) {
            notes.set(notes.indexOf(note), note);
        } else {
            note.id = nextId++;
            notes.add(note);
        }
        return note;
    }

    @Override
    public List<Note> getAllByCollectionName(String name) {
        // TODO: this returns null
        call("getAllByCollectionName");
        return notes.stream()
                .filter(n -> n.getCollectionName().equals(name))
                .toList();
    }

    @Override
    public <S extends Note> S save(S entity) {
        return null;
    }

    @Override
    public <S extends Note> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<Note> findById(Long aLong) {
        call("findById");
        return notes.stream()
                .filter(n -> n.getId() == aLong)
                .findFirst();
    }

    @Override
    public boolean existsById(Long aLong) {
        call("existsById");
        return findById(aLong).isPresent();
    }

    @Override
    public List<Note> findAll() {
        call("findAll");
        return notes;
    }

    @Override
    public List<Note> findAllById(Iterable<Long> longs) {
        return List.of();
    }

    @Override
    public long count() {
        call("count");
        return notes.size();
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public void delete(Note entity) {
        call("delete");
        notes.remove(entity);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {

    }

    @Override
    public void deleteAll(Iterable<? extends Note> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public List<Note> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<Note> findAll(Pageable pageable) {
        return null;
    }
}
