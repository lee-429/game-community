package com.gamecommunity.admin.controller;

import com.gamecommunity.post.dto.PostPage;
import java.security.Principal;
import com.gamecommunity.admin.service.AdminService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/admin/posts")
    public PostPage moderate(Principal principal, @RequestParam(defaultValue = "0") int page) {
        return service.moderate(principal, page);
    }
}
