package com.resumebuilderapi.controller;


import com.resumebuilderapi.dto.AuthResponse;
import com.resumebuilderapi.dto.RegisterRequest;
import com.resumebuilderapi.service.AuthService;

import com.resumebuilderapi.service.FileUploadService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.Map;


import static com.resumebuilderapi.util.AppConstants.*;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping(AUTH_CONTROLLER)
public class AuthController {
    private final AuthService authService;

    private final FileUploadService fileUploadService;


    @PostMapping(REGISTER)
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){


           AuthResponse response = authService.register(request);
           log.info("Response From Service: {}",response);
           return ResponseEntity.status(HttpStatus.CREATED).body(response);




    }

    @GetMapping(VERIFY_EMAIL)
    public ResponseEntity<?> verifyEmail(@RequestParam String token){
        log.info("Inside AuthController verifyEmail() {}",token);
        authService.verifEmail(token);


       return ResponseEntity.status(HttpStatus.OK).body(Map.of("message","email verified successfully"));


    }


    @PostMapping(UPLOAD_IMAGE)
    public ResponseEntity<?> uploadImage(@RequestPart("image")MultipartFile file) throws IOException {
        log.info("Inside AuthController uploadImage() {}",file.getBytes().toString());
      Map<String,String> response=  fileUploadService.uploadSingleImage(file);
    return ResponseEntity.ok(response);
    }


}
