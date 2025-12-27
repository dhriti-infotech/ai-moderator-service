//package com.dhriti.infotech.controller;
//
//import com.dhriti.infotech.model.Draft;
//import com.dhriti.infotech.service.AIModeratorService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/draft")
//public class SupportResponseDrafterController {
//
//    @Autowired
//    private AIModeratorService aiModeratorService;
//
//    @PostMapping("/support-response")
//    public Draft createSupportResponseDraft(@RequestBody Map<String, String> request) {
//        String context = request.get("context");
//        return aiModeratorService.generateDraftFromContext(context);
//    }
//}
//
