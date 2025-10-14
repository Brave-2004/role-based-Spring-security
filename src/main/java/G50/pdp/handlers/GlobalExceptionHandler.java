package G50.pdp.handlers;

import G50.pdp.dto.ErrorDTO;
import G50.pdp.exceptions.GroupAlreadyExistException;
import G50.pdp.exceptions.GroupNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "G50.pdp")
public class GlobalExceptionHandler {
    @ExceptionHandler(value = {GroupNotFoundException.class})
    public ResponseEntity<ErrorDTO> handler(GroupNotFoundException e) {
        ErrorDTO errorDTO = new ErrorDTO(
                e.getStatus().value(),
                e.getMessage()
        );
        return new ResponseEntity<>(errorDTO, HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(value = {GroupAlreadyExistException.class})
    public ResponseEntity<ErrorDTO> handler(GroupAlreadyExistException e) {
        ErrorDTO errorDTO = new ErrorDTO(
                e.getStatus().value(),
                e.getMessage()
        );
        return new ResponseEntity<>(errorDTO, HttpStatus.BAD_REQUEST);

    }

}
