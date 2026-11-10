package Domain.Validators;

///
/// @param <T> data type of the object to be validated
public abstract class AbstractValidator<T> implements ValidatorInterface<T>{
    StringBuilder errors = new StringBuilder();
    public void validate(){
        errors.setLength(0);
    }
}
