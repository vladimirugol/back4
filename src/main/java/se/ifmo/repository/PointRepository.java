package se.ifmo.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import se.ifmo.entity.PointEntity;
import se.ifmo.entity.UserEntity;

import java.util.List;

@Stateless
public class PointRepository {
    @PersistenceContext(unitName = "web4_persistence")
    EntityManager em;

    public void save(PointEntity point) {
        em.persist(point);
    }

    public List<PointEntity> getAll(UserEntity user){
        return em.createQuery("SELECT p FROM PointEntity p WHERE p.user = :user", PointEntity.class)
                .setParameter("user", user)
                .getResultList();
    }

}
