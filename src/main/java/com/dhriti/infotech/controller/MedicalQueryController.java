package com.dhriti.infotech.controller;

import com.dhriti.infotech.service.MedicalQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/medical")
public class MedicalQueryController {

    private final MedicalQueryService queryService;

    public MedicalQueryController(MedicalQueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/ask")
    public ResponseEntity<?> ask(@RequestBody Map<String, String> req) {

        String answer = queryService.ask(req.get("question"));

        return ResponseEntity.ok(Map.of(
                "summary", answer
        ));
    }
}
