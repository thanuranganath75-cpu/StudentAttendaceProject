package com.example.attendance;
import org.springframework.stereotype.Service;
import java.util.List;
@Service public class SubjectService {
 private final SubjectRepository repo;
 public SubjectService(SubjectRepository repo){this.repo=repo;}
 public List<Subject> all(){return repo.findAll();}
 public List<Subject> forTeacher(String username){return repo.findByTeacherUsernameIgnoreCase(username);}
 public Subject save(Subject s){if(s.getCode()==null||s.getCode().isBlank()||s.getName()==null||s.getName().isBlank()||s.getTeacherUsername()==null||s.getTeacherUsername().isBlank()||s.getBranch()==null||s.getBranch().isBlank()||s.getSemester()<1||s.getSemester()>8)throw new IllegalArgumentException("Enter subject code, name, branch, semester (1-8) and assigned teacher username.");return repo.save(s);}
 public void delete(Long id){repo.deleteById(id);}
}
