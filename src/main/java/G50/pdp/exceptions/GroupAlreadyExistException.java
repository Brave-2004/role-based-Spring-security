package G50.pdp.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public class GroupAlreadyExistException extends RuntimeException {
private HttpStatus status;

    public GroupAlreadyExistException(String name, HttpStatus status) {
        super("Group with name " + name + " already exists");
        this.status = status;
    }
}
 