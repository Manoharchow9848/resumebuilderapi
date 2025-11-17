package com.resumebuilderapi.service;

import com.resumebuilderapi.document.User;
import com.resumebuilderapi.dto.AuthResponse;
import com.resumebuilderapi.dto.RegisterRequest;
import com.resumebuilderapi.expection.ResourceExistException;
import com.resumebuilderapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
@Slf4j

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.base.url:http://localhost:8080}")
    private String appBaseUrl ;

    public AuthResponse register(RegisterRequest request){
       log.info("Inside AuthService : register(){}",request);

       if(userRepository.existsByEmail(request.getEmail())){
           throw new ResourceExistException("User already exist with this email");
       }

      User newUser = toDocument(request);


        userRepository.save(newUser);

        //TODO : Send verification email

        sendVerificationEmail(newUser);



      return  toResponse(newUser);

    }



    private void sendVerificationEmail(User newUser) {
        log.info("Inside AuthService sendVerificationEmail(){}: ",newUser);

        try{
             String link = appBaseUrl+"/api/auth/verify-email?token="+newUser.getVerificationToken();
            String html =
                    "<div style=\"font-family: Arial, sans-serif; background:#f7f7f7; padding:20px;\">" +
                            "<div style=\"max-width:600px; margin:0 auto; background:white; border-radius:8px; padding:20px; box-shadow:0 4px 10px rgba(0,0,0,0.1);\">" +

                            "<h2 style=\"color:#333; text-align:center;\">Verify Your Email</h2>" +

                            "<p style=\"font-size:16px; color:#555;\">Hi <strong>" + newUser.getName() + "</strong>,</p>" +
                            "<p style=\"font-size:15px; color:#555; line-height:1.6;\">" +
                            "Thank you for signing up! Please confirm your email address by clicking the button below. " +
                            "This helps us ensure your account security." +
                            "</p>" +

                            "<div style=\"text-align:center; margin:30px 0;\">" +
                            "<a href=\"" + link + "\" " +
                            "style=\"background:#4CAF50; color:white; padding:12px 22px; text-decoration:none; " +
                            "border-radius:6px; font-size:16px; font-weight:bold;\">" +
                            "Verify Email" +
                            "</a>" +
                            "</div>" +

                            "<p style=\"font-size:14px; color:#777;\">If the button doesn't work, copy and paste this link into your browser:</p>" +
                            "<p style=\"font-size:13px; color:#0066cc; word-break: break-all;\">" + link + "</p>" +

                            "<hr style=\"border:none; border-top:1px solid #eee; margin:30px 0;\"/>" +

                            "<p style=\"font-size:14px; color:#999; text-align:center;\">" +
                            "This verification link will expire in 24 hours." +
                            "</p>" +

                            "</div>" +
                            "</div>";

            emailService.sendHtmlEmail(newUser.getEmail(),"Verify Your Email",html);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send verification email "+e.getMessage());
        }
    }

    private AuthResponse toResponse(User newUser){
        return  AuthResponse.builder()
                .id(newUser.getId())
                .name(newUser.getName())
                .email(newUser.getEmail())
                .profileImageUrl(newUser.getProfileImageUrl())
                .subscriptionPlan(newUser.getSubscriptionPlan())
                .emailVerified(newUser.isEmailVerified())
                .createdAt(newUser.getCreatedAt())
                .updatedAt(newUser.getUpdatedAt())
                .build();
    }

    private User toDocument(RegisterRequest request){
        return  User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .profileImageUrl(request.getProfileImageUrl())
                .subscriptionPlan("Basic")
                .emailVerified(false)
                .verificationToken(UUID.randomUUID().toString())
                .verificationExpires(LocalDateTime.now().plusHours(24))
                .build();
    }

    public void verifEmail(String token){
        log.info("Inside AuthService verifyEmail() {} :",token);
      User user =  userRepository.findByVerificationToken(token)
                .orElseThrow(()->new RuntimeException("Invalid or Expired verification Token"));

      if(user.getVerificationExpires()!=null && user.getVerificationExpires().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Verifcaton Token is Expired. Please request New One.");
      }

      user.setEmailVerified(true);
      user.setVerificationToken(null);
      user.setVerificationExpires(null);
      userRepository.save(user);

    }


}
