package se.ifmo.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import se.ifmo.entity.UserEntity;

@Stateless
public class UserRepository {
    @PersistenceContext(unitName = "web4_persistence")
    private EntityManager em;

    public void save(UserEntity user){
        em.persist(user);
    }

    public UserEntity findByUserName(String username){
        try {
            // Criteria API
            return em.createQuery("SELECT u FROM UserEntity u WHERE u.username = :username", UserEntity.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e){
            return null;
        }
    }
}
