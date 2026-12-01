package gal.usc.etse.es.sigrate.controller;

import gal.usc.etse.es.sigrate.model.User;
import gal.usc.etse.es.sigrate.model.dto.UpdateDegreesDTO;
import gal.usc.etse.es.sigrate.model.dto.UserDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import gal.usc.etse.es.sigrate.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAlUsers() {
        return ResponseEntity.ok(users.get());
    }

    @GetMapping("/dto/{id}")
    public ResponseEntity<UserDTO> getUSerDtoById(@PathVariable Long id) {
        UserDTO dto = users.getById(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(Authentication auth) {
        return ResponseEntity.ok(users.getByUsername(auth.getName()));
    }

    @PutMapping("/me/degrees")
    public ResponseEntity<UserDTO> updateMyDegrees(Authentication auth,
                                                   @Valid @RequestBody UpdateDegreesDTO body) {
        return ResponseEntity.ok(users.updateDegrees(auth.getName(), body.degreeIds()));
    }
}
