package com.example.testing;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api",produces = {MediaType.APPLICATION_JSON_VALUE})
public class TestingController {

    @Autowired
    private TestingContactInfoDto testingContactInfoDto;


    @Value("${build.version}")
    private String build;

    @GetMapping("/build")
    public ResponseEntity<String> getBuild(){
        return ResponseEntity.status
                (HttpStatus.OK).body(build);
    }

    @GetMapping("/testingInfo")
    public ResponseEntity<TestingContactInfoDto> testingInfo(){
        return ResponseEntity.status(HttpStatus.OK).body(testingContactInfoDto);
    }
}
