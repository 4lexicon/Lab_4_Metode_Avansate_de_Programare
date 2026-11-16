package Repository;

import Domain.Entities.Entity;
import Domain.Validators.Exceptions.ValidationException;
import Domain.Validators.ValidatorInterface;
import Repository.Exceptions.PersistenceException;
import Repository.Exceptions.RepositoryException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

///
/// Stores the objects
/// @param <ID> ID data type of the identifier of the elements to be stored in the repository
/// @param <E> data type of the elements to be stored in the repository
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    private final String fileName;

    ///
    /// @param validator Validator
    /// @param fileName Path of the file to be read from
    public AbstractFileRepository(ValidatorInterface<E> validator, String fileName) {
        super(validator);
        this.fileName = fileName;
        readFromFile(this.fileName);
    }

    ///
    /// Adds the entity to the repository (if it's validated) and writes the changes to file
    /// @param e - The entity to be added
    @Override
    public Optional<E> add(E e) {
        Optional<E> entity = super.add(e);
        writeAllToFile();
        return entity;
    }

    ///
    /// Removes the entity with the identifier id (if it exists) and writes the changes to file
    /// @param id Identifier of the object to be removed from the repository
    /// @return A container containing the entity, if found, an empty otherwise
    @Override
    public Optional<E> remove(ID id) {
        Optional <E> entity = super.remove(id);
        writeAllToFile();
        return entity;
    }

    ///
    /// @param line The line to be parsed
    /// @return Returns the parsed String
    abstract E extractEntity(String line);


    ///
    /// @param e Entity to be parsed
    /// @return Returns the parsed Entity
    abstract String createEntityAsString(E e);

    ///
    /// Reads from file
    /// @param fileName Name of the file to be read from
    /// @throws PersistenceException if the read could not be performed
    /// @throws RepositoryException
    public void readFromFile(String fileName) {
        File f = new File(fileName);
        if(!f.exists()){
//            throw new PersistenceException("EROARE: Fisierul " + fileName + " nu exista");

            try {
                /*boolean isCreated =*/ f.createNewFile();
//                System.out.println("am creat");
            } catch (IOException e) {
                throw new PersistenceException("Nu s-a putut crea fisierul", e);
            }
        }
//        try(BufferedReader br = new BufferedReader(new FileReader(fileName))){
        try(Stream<String> lines = Files.lines(Path.of(fileName))){
            List<String> linii = lines.collect(Collectors.toList());
            IntStream.range(0, linii.size()).forEach(i ->{
                try{
                    E entity = extractEntity(linii.get(i));
                    super.add(entity);
                } catch(PersistenceException | ValidationException |ArrayIndexOutOfBoundsException e){
                    throw new RepositoryException("Eroare la linia " + (i+1) + ": " + e.getMessage() + " in documentul " + fileName, e);
                }

            });
        } catch(IOException e){
            throw new PersistenceException(e.getMessage(), e); // pt IOException && FileNotFoundException
        }
    }

    ///
    /// Writes to file
    /// @throws RepositoryException if the write could not be performed
    public void writeAllToFile() {
        List<String> linii = elements.stream()
                .map(this::createEntityAsString)
                .collect(Collectors.toList());
        try {
            Files.write(Path.of(fileName), linii);

        }catch(IOException e){
            throw new RepositoryException(e.getMessage(), e);
        }
    }

    ///
    /// @return Name of the file to be read from
    public String getFileName() {
        return this.fileName;
    }


}
