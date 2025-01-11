package server.api;

import commons.Collection;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import server.database.CollectionRepository;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class NoteControllerTest {

    public int nextInt;
    private MyRandom random;
    private TestNoteRepository repo;

    private NoteController sut;

    @BeforeEach
    void setUp() {
        random = new MyRandom();
        repo = new TestNoteRepository();
        sut = new NoteController(repo, new CollectionController(new CollectionRepository() {
            @Override
            public boolean existsByName(String name) {
                return false;
            }

            @Override
            public Optional<Collection> findByName(String name) {
                return Optional.empty();
            }

            @Override
            public void deleteAllInBatch(Iterable<Collection> collections) {

            }

            @Override
            public void flush() {

            }

            @Override
            public <S extends Collection> S saveAndFlush(S entity) {
                return null;
            }

            @Override
            public <S extends Collection> List<S> saveAllAndFlush(Iterable<S> entities) {
                return List.of();
            }

            @Override
            public void deleteAllByIdInBatch(Iterable<Long> longs) {

            }

            @Override
            public void deleteAllInBatch() {

            }

            @Override
            public Collection getOne(Long aLong) {
                return null;
            }

            @Override
            public Collection getById(Long aLong) {
                return null;
            }

            @Override
            public Collection getReferenceById(Long aLong) {
                return null;
            }

            @Override
            public <S extends Collection> List<S> findAll(Example<S> example) {
                return List.of();
            }

            @Override
            public <S extends Collection> List<S> findAll(Example<S> example, Sort sort) {
                return List.of();
            }

            @Override
            public <S extends Collection> List<S> saveAll(Iterable<S> entities) {
                return List.of();
            }

            @Override
            public List<Collection> findAll() {
                return List.of();
            }

            @Override
            public List<Collection> findAllById(Iterable<Long> longs) {
                return List.of();
            }

            @Override
            public <S extends Collection> S save(S entity) {
                return null;
            }

            @Override
            public Optional<Collection> findById(Long aLong) {
                return Optional.empty();
            }

            @Override
            public boolean existsById(Long aLong) {
                return false;
            }

            @Override
            public long count() {
                return 0;
            }

            @Override
            public void deleteById(Long aLong) {

            }

            @Override
            public void delete(Collection entity) {

            }

            @Override
            public void deleteAllById(Iterable<? extends Long> longs) {

            }

            @Override
            public void deleteAll(Iterable<? extends Collection> entities) {

            }

            @Override
            public void deleteAll() {

            }

            @Override
            public List<Collection> findAll(Sort sort) {
                return List.of();
            }

            @Override
            public Page<Collection> findAll(Pageable pageable) {
                return null;
            }

            @Override
            public <S extends Collection> Optional<S> findOne(Example<S> example) {
                return Optional.empty();
            }

            @Override
            public <S extends Collection> Page<S> findAll(Example<S> example, Pageable pageable) {
                return null;
            }

            @Override
            public <S extends Collection> long count(Example<S> example) {
                return 0;
            }

            @Override
            public <S extends Collection> boolean exists(Example<S> example) {
                return false;
            }

            @Override
            public <S extends Collection, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
                return null;
            }
        }));
    }

    @Test
    void getAll() {
    }

    @Test
    void getById() {
    }

    @Test
    void isInDB() {
    }

    @Test
    void add() {
        sut.add("Collection1", new Note("Note1", "Content of note 1"));
        assertEquals(1, repo.count());
        assertEquals(List.of("saveAndFlush"), repo.calledMethods);
    }

    @Test
    void edit() {
    }

    @Test
    void delete() {
    }

    @Test
    void get() {
    }

    @SuppressWarnings("serial")
    public class MyRandom extends Random {

        public boolean wasCalled = false;

        @Override
        public int nextInt(int bound) {
            wasCalled = true;
            return nextInt;
        }
    }
}