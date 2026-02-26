package com.example.CRUD.controller;
import com.example.CRUD.dto.FollowStatusResponseDto;
import com.example.CRUD.entity.User;
import com.example.CRUD.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow")
public class FollowController {

    @Autowired
    private FollowService followService;

    @GetMapping("/followers")
    public List<User> getFollowers(Authentication authentication) {
        return followService.getFollowers(authentication.getName());
    }

    @GetMapping("/following")
    public List<User> getFollowing(Authentication authentication) {
        return followService.getFollowing(authentication.getName());
    }

    @PostMapping("/{userId}")
    public FollowStatusResponseDto requestFollow(@PathVariable Long userId,
                                                 Authentication authentication) {

        String currentUsername = authentication.getName();
        return followService.requestFollow(userId, currentUsername);
    }

    @GetMapping("/status/{userId}")
    public FollowStatusResponseDto getFollowStatus(@PathVariable Long userId,
                                                   Authentication authentication) {
        return followService.getFollowStatus(userId, authentication.getName());
    }

    @PostMapping("/accept/{userId}")
    public FollowStatusResponseDto acceptFollowRequest(@PathVariable Long userId,
                                                       Authentication authentication) {
        return followService.acceptFollowRequest(userId, authentication.getName());
    }

    @PostMapping("/reject/{userId}")
    public FollowStatusResponseDto rejectFollowRequest(@PathVariable Long userId,
                                                       Authentication authentication) {
        return followService.rejectFollowRequest(userId, authentication.getName());
    }
}
