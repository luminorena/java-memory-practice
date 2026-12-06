package training.login;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ott.GenerateOneTimeTokenRequest;
import org.springframework.security.authentication.ott.OneTimeTokenAuthenticationToken;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "workshop.password=workshop-test-password")
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
class LoginTest {
    @Autowired MockMvc mvc;
    @Autowired OneTimeTokenService invitations;
    @MockitoSpyBean ProviderManager manager;
    @MockitoSpyBean DaoAuthenticationProvider passwords;

    @Test
    void passwordOpensHostSession() throws Exception {
        MockHttpSession host = loginAsHost();
        mvc.perform(get("/me").session(host))
                .andExpect(status().isOk()).andExpect(content().string("host"));
        verify(passwords).authenticate(isA(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(formLogin().user("host").password("incorrect"))
                .andExpect(redirectedUrl("/login?error")).andExpect(unauthenticated());
    }

    @Test
    void issuingAnInvitationRequiresHostLoginAndCsrf() throws Exception {
        mvc.perform(post("/invitations").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(unauthenticated());
        mvc.perform(post("/invitations").session(loginAsHost()))
                .andExpect(status().isForbidden());
    }

    @Test
    void providerAuthenticatesAnIssuedInvitationOnce() {
        assertThat(manager.getProviders())
                .filteredOn(provider -> provider.supports(OneTimeTokenAuthenticationToken.class))
                .singleElement()
                .satisfies(provider -> assertThat(provider.supports(UsernamePasswordAuthenticationToken.class))
                        .isFalse());

        String code = invitations.generate(new GenerateOneTimeTokenRequest("invited-reader")).getTokenValue();
        var result = manager.authenticate(OneTimeTokenAuthenticationToken.unauthenticated(code));
        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getName()).isEqualTo("invited-reader");
        assertThat(result.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_GUEST").doesNotContain("ROLE_HOST");
        assertThat(result.getCredentials()).isNotEqualTo(code);
        assertThatThrownBy(() -> manager.authenticate(OneTimeTokenAuthenticationToken.unauthenticated(code)))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void invitationOpensOneGuestSession() throws Exception {
        String code = mvc.perform(post("/invitations").session(loginAsHost()).with(csrf()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        var success = loginByCode(code).andExpect(redirectedUrl("/me"))
                .andExpect(authenticated().withUsername("guest").withRoles("GUEST")).andReturn();
        verify(manager).authenticate(isA(OneTimeTokenAuthenticationToken.class));
        verify(passwords, never()).authenticate(isA(OneTimeTokenAuthenticationToken.class));

        var guest = (MockHttpSession) success.getRequest().getSession(false);
        mvc.perform(get("/me").session(guest))
                .andExpect(status().isOk()).andExpect(content().string("guest"));
        mvc.perform(post("/invitations").session(guest).with(csrf())).andExpect(status().isForbidden());
        loginByCode(code).andExpect(status().isUnauthorized()).andExpect(unauthenticated());
    }

    @Test
    void invitationFilterSendsUnknownCodeToSharedManagerAndReturns401() throws Exception {
        loginByCode("unknown").andExpect(status().isUnauthorized()).andExpect(unauthenticated());
        verify(manager).authenticate(isA(OneTimeTokenAuthenticationToken.class));
    }

    @Test
    void invitationLoginRequiresCsrfBeforeCallingTheManager() throws Exception {
        mvc.perform(post("/login/ott").param("token", "unused"))
                .andExpect(status().isForbidden()).andExpect(unauthenticated());
        verify(manager, never()).authenticate(isA(OneTimeTokenAuthenticationToken.class));
    }

    private MockHttpSession loginAsHost() throws Exception {
        var result = mvc.perform(formLogin().user("host").password("workshop-test-password"))
                .andExpect(redirectedUrl("/me")).andExpect(authenticated().withUsername("host")).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private ResultActions loginByCode(String code) throws Exception {
        return mvc.perform(post("/login/ott").param("token", code).with(csrf()));
    }
}
