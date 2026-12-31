package com.aqualink;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service
public class PortalService {
private final AccountRepository users; private final ComplaintRepository complaints; private final HistoryRepository history;
private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
public PortalService(AccountRepository u,ComplaintRepository c,HistoryRepository h){users=u;complaints=c;history=h;}
static void fail(HttpStatus s,String m){throw new ResponseStatusException(s,m);}
@Transactional public Account register(String name,String email,String password,String role,String code,String adminCode,String staffCode){
email=email.trim().toLowerCase(Locale.ROOT); role=role.toUpperCase(Locale.ROOT);
if(name.isBlank()||email.isBlank()||password.length()<8) fail(HttpStatus.BAD_REQUEST,"Name, email and password (8+ characters) required");
if(!Set.of("CITIZEN","STAFF","ADMIN").contains(role)) fail(HttpStatus.BAD_REQUEST,"Invalid role");
if(role.equals("ADMIN")&&!adminCode.equals(code)||role.equals("STAFF")&&!staffCode.equals(code)) fail(HttpStatus.FORBIDDEN,"Invalid invitation code");
if(users.findByEmail(email).isPresent()) fail(HttpStatus.CONFLICT,"Email already registered");
Account a=new Account();a.name=name.trim();a.email=email;a.passwordHash=encoder.encode(password);a.role=role;return users.save(a);
}
public Account login(String email,String password){Account a=users.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login")); if(!encoder.matches(password,a.passwordHash)) fail(HttpStatus.UNAUTHORIZED,"Invalid login");return a;}
public Account account(Long id){return users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Login required"));}
public void role(Account a,String r){if(!a.role.equals(r)) fail(HttpStatus.FORBIDDEN,"Not allowed");}
public List<Account> staff(Account a){role(a,"ADMIN");return users.findAll().stream().filter(u->u.role.equals("STAFF")).toList();}
public List<Complaint> list(Account a){return switch(a.role){case "ADMIN"->complaints.findAll();case "STAFF"->complaints.findByStaffId(a.id);default->complaints.findByCitizenId(a.id);};}
private void log(Long id,String msg){History h=new History();h.complaintId=id;h.message=msg;history.save(h);}
@Transactional public Complaint create(Account a,String title,String description,String locality){role(a,"CITIZEN");if(title.isBlank()||description.isBlank()||locality.isBlank())fail(HttpStatus.BAD_REQUEST,"All fields required");Complaint c=new Complaint();c.citizenId=a.id;c.title=title;c.description=description;c.locality=locality;complaints.save(c);log(c.id,"Complaint submitted");return c;}
@Transactional public Complaint assign(Account a,Long id,Long staffId){role(a,"ADMIN");Complaint c=locked(id);if(c.staffId!=null||!c.status.equals("SUBMITTED"))fail(HttpStatus.CONFLICT,"Already assigned; cannot assign again");Account s=account(staffId);role(s,"STAFF");c.staffId=s.id;c.staffName=s.name;c.status="ASSIGNED";log(id,"Assigned to "+s.name);return c;}
private Complaint locked(Long id){return complaints.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Complaint not found"));}
@Transactional public Complaint update(Account a,Long id,String status){Complaint c=locked(id);role(a,"STAFF");if(!Objects.equals(c.staffId,a.id))fail(HttpStatus.FORBIDDEN,"Not your complaint");if(!(c.status.equals("ASSIGNED")&&status.equals("IN_PROGRESS")||c.status.equals("IN_PROGRESS")&&status.equals("RESOLVED")))fail(HttpStatus.CONFLICT,"Invalid status transition");c.status=status;log(id,status);return c;}
@Transactional public Complaint close(Account a,Long id){role(a,"ADMIN");Complaint c=locked(id);if(!c.status.equals("RESOLVED"))fail(HttpStatus.CONFLICT,"Only resolved complaints can be closed");c.status="CLOSED";log(id,"CLOSED");return c;}
@Transactional(readOnly=true) public List<History> history(Account a,Long id){Complaint c=complaints.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!a.role.equals("ADMIN")&&!Objects.equals(a.id,c.citizenId)&&!Objects.equals(a.id,c.staffId))fail(HttpStatus.FORBIDDEN,"Not allowed");return history.findByComplaintIdOrderByIdAsc(id);}
}
