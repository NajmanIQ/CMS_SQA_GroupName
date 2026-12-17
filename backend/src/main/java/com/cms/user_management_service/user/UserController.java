package com.cms.user_management_service.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    public record ProfileResponse(String fullName, String email, String role) { }

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Any logged-in user can read their own profile. Needs the header: Authorization: Bearer <token> */
    @GetMapping("/me")
    public ProfileResponse me(@RequestHeader(value = "Authorization", required = false) String header) {
        User user = userService.authenticate(BearerToken.fromHeader(header));
        return new ProfileResponse(user.fullName(), user.email(), user.role().name());
    }
}
