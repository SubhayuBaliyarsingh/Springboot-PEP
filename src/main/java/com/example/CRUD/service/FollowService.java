package com.example.CRUD.service;


import com.example.CRUD.dto.FollowStatusResponseDto;
import com.example.CRUD.entity.Follow;
import com.example.CRUD.entity.FollowStatus;
import com.example.CRUD.entity.User;
import com.example.CRUD.repository.FollowRepository;
import com.example.CRUD.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FollowService {


    @Autowired
    FollowRepository followRepository;
    @Autowired
    UserRepository userRepository;

    public List<User> getFollowers(String username)
    {
        User user = userRepository.findByUsername(username);
        List<Follow> followers = followRepository.findByFollowingIdAndFollowStatus(user.getId() , FollowStatus.FOLLOWING) ;

        List<User> users = new ArrayList<>() ;

        for(Follow follower : followers)
            {
                users.add(follower.getFollower());
            }

        return users;

    }

    public List<User> getFollowing(String username)
    {
        User user = userRepository.findByUsername(username);
        List<Follow> followers = followRepository.findByFollowerIdAndFollowStatus(user.getId() , FollowStatus.FOLLOWING) ;

        List<User> users = new ArrayList<>() ;

        for(Follow follower : followers)
        {
            users.add(follower.getFollowing());
        }

        return users;
    }

    public FollowStatusResponseDto getFollowStatus(long userId, String username) {
        User follower = userRepository.findByUsername(username);
        if (follower.getId() == userId) {
            return new FollowStatusResponseDto("SELF", "Cannot follow yourself");
        }

        Optional<Follow> existingFollow =
                followRepository.findByFollowerIdAndFollowingId(follower.getId(), userId);

        if (existingFollow.isPresent()) {
            FollowStatus status = existingFollow.get().getFollowStatus();
            return new FollowStatusResponseDto(status.name(), "Follow relationship already exists");
        }

        return new FollowStatusResponseDto("NONE", "No follow request exists");
    }

    public FollowStatusResponseDto requestFollow(long userId, String username){
        User follower = userRepository.findByUsername(username);
        if (follower.getId() == userId) {
            return new FollowStatusResponseDto("SELF", "Cannot follow yourself");
        }

        User following = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Follow> existingFollow =
                followRepository.findByFollowerIdAndFollowingId(follower.getId(), following.getId());

        if(existingFollow.isPresent()){
            FollowStatus status = existingFollow.get().getFollowStatus();
            if (status == FollowStatus.PENDING) {
                return new FollowStatusResponseDto("PENDING", "Follow request is already pending");
            }
            if (status == FollowStatus.FOLLOWING) {
                return new FollowStatusResponseDto("FOLLOWING", "You already follow this user");
            }
            return new FollowStatusResponseDto(status.name(), "Follow relationship already exists");
        }

        Follow follow = new Follow();
        follow.setFollowing(following);
        follow.setFollower(follower);
        follow.setFollowStatus(FollowStatus.PENDING);
        followRepository.save(follow);

        return new FollowStatusResponseDto("PENDING", "Follow request sent");
    }

    public FollowStatusResponseDto acceptFollowRequest(long followerId, String username) {
        User currentUser = userRepository.findByUsername(username);
        Optional<Follow> existingFollow =
                followRepository.findByFollowerIdAndFollowingId(followerId, currentUser.getId());

        if (existingFollow.isEmpty()) {
            return new FollowStatusResponseDto("NONE", "No follow request found");
        }

        Follow follow = existingFollow.get();
        if (follow.getFollowStatus() == FollowStatus.FOLLOWING) {
            return new FollowStatusResponseDto("FOLLOWING", "Follow request already accepted");
        }
        if (follow.getFollowStatus() == FollowStatus.REJECTED) {
            return new FollowStatusResponseDto("REJECTED", "Follow request already rejected");
        }

        follow.setFollowStatus(FollowStatus.FOLLOWING);
        followRepository.save(follow);
        return new FollowStatusResponseDto("FOLLOWING", "Follow request accepted");
    }

    public FollowStatusResponseDto rejectFollowRequest(long followerId, String username) {
        User currentUser = userRepository.findByUsername(username);
        Optional<Follow> existingFollow =
                followRepository.findByFollowerIdAndFollowingId(followerId, currentUser.getId());

        if (existingFollow.isEmpty()) {
            return new FollowStatusResponseDto("NONE", "No follow request found");
        }

        Follow follow = existingFollow.get();
        if (follow.getFollowStatus() == FollowStatus.REJECTED) {
            return new FollowStatusResponseDto("REJECTED", "Follow request already rejected");
        }
        if (follow.getFollowStatus() == FollowStatus.FOLLOWING) {
            return new FollowStatusResponseDto("FOLLOWING", "Follow request already accepted");
        }

        follow.setFollowStatus(FollowStatus.REJECTED);
        followRepository.save(follow);
        return new FollowStatusResponseDto("REJECTED", "Follow request rejected");
    }
}
