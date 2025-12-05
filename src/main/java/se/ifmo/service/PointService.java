package se.ifmo.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import se.ifmo.dto.PointRequest;
import se.ifmo.dto.PointResponse;
import se.ifmo.entity.PointEntity;
import se.ifmo.entity.UserEntity;
import se.ifmo.repository.PointRepository;
import se.ifmo.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static se.ifmo.validation.HitChecker.checkHit;
import static se.ifmo.validation.PointValidation.validate;

@Stateless
public class PointService {

    @Inject
    PointRepository pointRepository;

    @Inject
    private UserRepository userRepository;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("HH:mm:ss");

    public PointEntity process(PointRequest p, String username){
        List<String> errors = validate(p);
        if (!errors.isEmpty()){
            return null;
        }
        UserEntity user = userRepository.findByUserName(username);
        if (user == null) {
            return null;
        }
        long startTime = System.nanoTime();
        boolean isHit = checkHit(p);
        PointEntity point = PointEntity.builder().
                x(p.getX()).
                y(p.getY()).
                r(p.getR()).
                isHit(isHit).
                executionTime(System.nanoTime() - startTime).
                currentTime(LocalDateTime.now()).
                user(user).
                build();
        pointRepository.save(point);
        return point;
    }

    public List<PointEntity> getAll(String username) {
        UserEntity user = userRepository.findByUserName(username);
        if (user == null) {
            return List.of();
        }
        return pointRepository.getAll(user);
    }

    public PointResponse toDto(PointEntity e) {
        PointResponse dto = new PointResponse();
        dto.setPid(e.getPid());
        dto.setX(e.getX());
        dto.setY(e.getY());
        dto.setR(e.getR());
        dto.setHit(e.isHit());
        dto.setCurrentTime(e.getCurrentTime());
        dto.setExecutionTime(e.getExecutionTime());
        return dto;
    }


}
