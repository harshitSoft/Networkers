package com.networkers.joinrequest;

import com.networkers.common.ApiResponse;
import com.networkers.chapter.Chapter;
import com.networkers.chapter.ChapterRepository;
import com.networkers.mail.AccountMailService;
import com.networkers.security.CurrentUser;
import com.networkers.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class JoinRequestController {
    private final JoinRequestRepository requests; private final UserRepository users; private final ChapterRepository chapters; private final AccountMailService mail;
    @Value("${app.jwt.secret}") private String inviteSecret;
    @Value("${app.frontend-url:https://networkers.family}") private String frontendUrl;
    public JoinRequestController(JoinRequestRepository requests,UserRepository users,ChapterRepository chapters,AccountMailService mail){this.requests=requests;this.users=users;this.chapters=chapters;this.mail=mail;}
    @PostMapping("/join-requests") public ApiResponse<JoinRequest> submit(@Valid @RequestBody Request body){
        if(users.existsByEmail(body.email())) throw new IllegalArgumentException("An account already exists for this email");
        if(requests.existsByEmailIgnoreCaseAndStatusIn(body.email(),List.of(JoinRequestStatus.PENDING,JoinRequestStatus.ACCEPTED))) throw new IllegalStateException("A request for this email is already under review");
        JoinRequest r=new JoinRequest();r.setFullName(body.fullName().trim());r.setEmail(body.email().trim().toLowerCase());r.setMobile(body.mobile().trim());r.setBusinessName(body.businessName());r.setBusinessCategory(body.businessCategory());r.setLocation(body.location());r.setMessage(body.message());
        if(body.chapterId()!=null){Chapter chapter=chapters.findById(body.chapterId()).filter(Chapter::isActive).orElseThrow(()->new IllegalArgumentException("Select an active chapter"));r.setChapter(chapter);}
        return ApiResponse.ok("Your request has been sent to the Networkers admin",requests.save(r));
    }
    @PostMapping("/chapter-invites") public ApiResponse<InviteResult> invite(@Valid @RequestBody Invite body){
        CurrentUser.get();
        Chapter chapter=chapters.findById(body.chapterId()).filter(Chapter::isActive).orElseThrow(()->new IllegalArgumentException("Select an active chapter"));
        String recipient=body.email().trim().toLowerCase();
        String token=makeToken(chapter.getId(),Instant.now().plusSeconds(30L*24*60*60).getEpochSecond());
        String link=frontendUrl.replaceAll("/+$","")+"/join?chapterId="+chapter.getId()+"&invite="+token;
        mail.sendChapterInvitation(body.recipientName()==null||body.recipientName().isBlank()?"there":body.recipientName().trim(),recipient,chapter.getChapterName(),chapter.getLocation(),link);
        return ApiResponse.ok("Chapter invitation sent",new InviteResult(chapter.getId(),chapter.getChapterName(),recipient,link));
    }
    @GetMapping("/chapter-invites/validate") public ApiResponse<InviteChapter> validateInvite(@RequestParam Long chapterId,@RequestParam String invite){
        long expiry=validateToken(chapterId,invite);
        if(expiry<Instant.now().getEpochSecond())throw new ResponseStatusException(HttpStatus.GONE,"This chapter invitation has expired");
        Chapter c=chapters.findById(chapterId).filter(Chapter::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Chapter not found"));
        return ApiResponse.ok("Chapter invitation",new InviteChapter(c.getId(),c.getChapterName(),c.getLocation()));
    }
    private String makeToken(Long chapterId,long expiry){String payload=chapterId+":"+expiry;String encoded=Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));return encoded+"."+sign(encoded);}
    private long validateToken(Long chapterId,String token){try{String[] p=token.split("\\.",2);if(p.length!=2||!java.security.MessageDigest.isEqual(sign(p[0]).getBytes(java.nio.charset.StandardCharsets.UTF_8),p[1].getBytes(java.nio.charset.StandardCharsets.UTF_8)))throw new Exception();String[] data=new String(Base64.getUrlDecoder().decode(p[0]),java.nio.charset.StandardCharsets.UTF_8).split(":");if(data.length!=2||Long.parseLong(data[0])!=chapterId)throw new Exception();return Long.parseLong(data[1]);}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid chapter invitation");}}
    private String sign(String value){try{Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(inviteSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8),"HmacSHA256"));return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException("Could not sign chapter invitation",e);}}
    @GetMapping("/admin/join-requests") public ApiResponse<List<JoinRequest>> all(){return ApiResponse.ok("Join requests",requests.findByStatusInOrderByCreatedAtDesc(List.of(JoinRequestStatus.PENDING,JoinRequestStatus.ACCEPTED)));}
    @PutMapping("/admin/join-requests/{id}/accept") public ApiResponse<JoinRequest> accept(@PathVariable Long id){JoinRequest r=get(id);if(r.getStatus()!=JoinRequestStatus.PENDING)throw new IllegalStateException("Only pending requests can be accepted");r.setStatus(JoinRequestStatus.ACCEPTED);return ApiResponse.ok("Request accepted",requests.save(r));}
    @PutMapping("/admin/join-requests/{id}/reject") public ApiResponse<JoinRequest> reject(@PathVariable Long id){JoinRequest r=get(id);if(r.getStatus()==JoinRequestStatus.ACCOUNT_CREATED)throw new IllegalStateException("An account has already been created");r.setStatus(JoinRequestStatus.REJECTED);return ApiResponse.ok("Request rejected",requests.save(r));}
    private JoinRequest get(Long id){return requests.findById(id).orElseThrow(()->new jakarta.persistence.EntityNotFoundException("Join request not found"));}
    public record Request(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank String mobile,String businessName,String businessCategory,String location,String message,Long chapterId){}
    public record Invite(@jakarta.validation.constraints.NotNull Long chapterId,@Email @NotBlank String email,String recipientName){}
    public record InviteResult(Long chapterId,String chapterName,String email,String joinUrl){}
    public record InviteChapter(Long id,String chapterName,String location){}
}
