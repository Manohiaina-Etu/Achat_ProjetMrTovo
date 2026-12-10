package mg.entreprise.gestionachats.common.exception;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.dao.DataIntegrityViolationException;
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
    public String absent(ResourceNotFoundException e, Model m) { m.addAttribute("message",e.getMessage()); return "errors/404"; }
    @ExceptionHandler(BusinessRuleException.class) @ResponseStatus(HttpStatus.CONFLICT)
    public String metier(BusinessRuleException e, Model m) { m.addAttribute("message",e.getMessage()); return "errors/409"; }
    @ExceptionHandler(DataIntegrityViolationException.class) @ResponseStatus(HttpStatus.CONFLICT)
    public String contrainte(Model m) { m.addAttribute("message","Opération refusée : contrainte de données ou enregistrement concurrent. Actualisez la page."); return "errors/409"; }
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class) @ResponseStatus(HttpStatus.FORBIDDEN)
    public String interdit() { return "errors/403"; }
}
