package com.aqualink;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpSession;
import java.util.*;
@RestController @RequestMapping("/api")
public class PortalController {
private final PortalService s;
@Value("${app.admin-code}") private String adminCode;
@Value("${app.staff-code}") private String staffCode;
public PortalController(PortalService s){this.s=s;}
private Account me(HttpSession session){Long id=(Long)session.getAttribute("uid");if(id==null)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Login required");return s.account(id);}
public record Register(String name,String email,String password,String role,String code){}
public record Login(String email,String password){}
public record NewComplaint(String title,String description,String locality){}
public record Assign(Long staffId){}
public record Status(String status){}
@PostMapping("/register") public Account register(@RequestBody Register r){return s.register(r.name(),r.email(),r.password(),r.role(),r.code()==null?"":r.code(),adminCode,staffCode);}
@PostMapping("/login") public Account login(@RequestBody Login r,jakarta.servlet.http.HttpServletRequest request){HttpSession session=request.getSession();Account a=s.login(r.email(),r.password());session.invalidate(); HttpSession fresh=request.getSession(true);fresh.setAttribute("uid",a.id);return a;}
// Login uses a separate method below to establish the authenticated session.
@GetMapping("/me") public Account current(HttpSession session){return me(session);}
@PostMapping("/logout") public void logout(HttpSession session){session.invalidate();}
@GetMapping("/staff") public List<Account> staff(HttpSession session){return s.staff(me(session));}
@GetMapping("/complaints") public List<Complaint> list(HttpSession session){return s.list(me(session));}
@PostMapping("/complaints") public Complaint create(@RequestBody NewComplaint r,HttpSession session){return s.create(me(session),r.title(),r.description(),r.locality());}
@PostMapping("/complaints/{id}/assign") public Complaint assign(@PathVariable Long id,@RequestBody Assign r,HttpSession session){return s.assign(me(session),id,r.staffId());}
@PostMapping("/complaints/{id}/status") public Complaint status(@PathVariable Long id,@RequestBody Status r,HttpSession session){return s.update(me(session),id,r.status());}
@PostMapping("/complaints/{id}/close") public Complaint close(@PathVariable Long id,HttpSession session){return s.close(me(session),id);}
@GetMapping("/complaints/{id}/history") public List<History> history(@PathVariable Long id,HttpSession session){return s.history(me(session),id);}
}
