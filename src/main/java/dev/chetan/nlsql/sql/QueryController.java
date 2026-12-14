package dev.chetan.nlsql.sql;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class QueryController {

    public record AskRequest(String question) {
    }

    private final NlToSqlService service;

    public QueryController(NlToSqlService service) {
        this.service = service;
    }

    @PostMapping("/ask")
    public QueryResponse ask(@RequestBody AskRequest request) {
        return service.ask(request.question());
    }

    /** The model can write SQL that is valid-looking but fails, e.g. a wrong column name. */
    @ExceptionHandler(DataAccessException.class)
    ProblemDetail sqlFailed(DataAccessException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY,
                "The generated SQL failed: " + e.getMostSpecificCause().getMessage());
    }
}
