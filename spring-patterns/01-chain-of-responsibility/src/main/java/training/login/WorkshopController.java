package training.login;

import java.security.Principal;
import java.time.Duration;

import org.springframework.security.authentication.ott.GenerateOneTimeTokenRequest;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class WorkshopController {
    private final OneTimeTokenService invitations;

    WorkshopController(OneTimeTokenService invitations) {
        this.invitations = invitations;
    }

    @GetMapping("/me")
    String me(Principal principal) {
        return principal.getName();
    }

    @PostMapping("/invitations")
    String inviteGuest() {
        return invitations.generate(new GenerateOneTimeTokenRequest("guest", Duration.ofMinutes(5)))
                .getTokenValue();
    }

    @GetMapping("/csrf")
    String csrf(CsrfToken token) {
        return token.getToken();
    }
}
