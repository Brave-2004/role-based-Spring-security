package G50.pdp.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
@Getter
@ResponseStatus(value = HttpStatus.NOT_FOUND,reason = "Group not found")
public class GroupNotFoundException extends RuntimeException {
    private HttpStatus status;

    public GroupNotFoundException(String message) {
        super(message);
    }

    public GroupNotFoundException(Integer id, HttpStatus status) {
        this("Group not found with id:"+id);
    }

}
