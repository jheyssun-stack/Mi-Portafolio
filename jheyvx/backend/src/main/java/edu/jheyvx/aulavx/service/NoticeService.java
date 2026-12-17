package edu.jheyvx.aulavx.service;
import edu.jheyvx.aulavx.entity.CampusNotice;
import edu.jheyvx.aulavx.repo.CampusRepos.Notices;
import org.springframework.stereotype.Service;
@Service public class NoticeService {
 private final Notices notices;
 public NoticeService(Notices notices){this.notices=notices;}
 public void send(String email,String type,String title,String message,String link){
  CampusNotice n=new CampusNotice(); n.recipient=email; n.type=type; n.title=title; n.message=message; n.link=link; notices.save(n);
 }
}