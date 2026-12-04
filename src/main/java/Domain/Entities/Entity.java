// Putem folosi Entity daca avem mai multe tipuri de ID-uri de exemplu
// Am considerat ca nu este necesar aici
package Domain.Entities;

import java.util.Objects;

///           The class used to extend from for other classes in the project
/// @param <T> Generic data type to be used as the ID of an Entity
public abstract class Entity<T> {
    private T ID;

    ///
    /// @param ID identifier of the entity
    public Entity(T ID) {
        this.ID = ID;
    }

    ///
    /// @return The identifier of the object
    public T getId() {
        return ID;
    }

/*    ///
    /// @param t the reference object with which to compare.
    /// @return True if the objects are equal, False otherwise*/
//    public boolean equals(Entity<T> t) {
//        return this.getID() == t.getID();
//    }

    ///
    /// @param obj the reference object with which to compare.
    /// @return true if they are equal, false otherwise
    @Override
    public boolean equals(Object obj) {
        if(obj == this){
            return true;
        }

        if(!(obj instanceof Entity<?>)) {
            return false;
        }
        Entity<?> entityIDobj = (Entity<?>) obj;
        return (Objects.equals(this.getId(), entityIDobj.getId()));
    }

    ///
    /// @return The object's hashcode
    @Override
    public int hashCode() {
        return Objects.hashCode(this.getId());
    }
}
