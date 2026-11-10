package Domain.Validators;

///
/// @param <T> Generic data type
@FunctionalInterface
public interface ValidatorInterface<T> {
    ///
    /// @param t the entity to validate
    void validate(T t);

    ///
    /// @param other the other validator to be used
    /// @return nothing if the object is correct
    default ValidatorInterface<T> andThen(ValidatorInterface<T> other){
        return (t) ->{this.validate(t); other.validate(t);};
    }
}
