package ra.edu;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final List<String> courses = List.of("Java Basics", "Spring Boot", "Microservices");

    @GetMapping
    public List<String> getCourses(@RequestHeader("X-User-Role") String role) {
        // Ai có token hợp lệ đều xem được danh sách
        return courses;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable int id,
                                               @RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only ADMIN can delete courses");
        }
        return ResponseEntity.ok("Course " + id + " deleted");
    }

    @PostMapping
    @PreAuthorize("hasAuthority('INSTRUCTOR')")
    public ResponseEntity<String> addCourse(@RequestBody String courseName) {
        courses.add(courseName);
        return ResponseEntity.ok("Course added: " + courseName);
    }
}
