package se.ifmo.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import se.ifmo.entity.RefreshTokenEntity;

import java.util.List;
import java.util.Optional;

@Stateless
public class TokenRepository {
    @PersistenceContext(unitName = "web4_persistence")
    private EntityManager em;

    public Optional<RefreshTokenEntity> findByToken(String token) {
        try {
            return Optional.of(
                    em.createQuery("select t from RefreshTokenEntity t where t.token = :token", RefreshTokenEntity.class)
                            .setParameter("token", token)
                            .getSingleResult()
            );
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<RefreshTokenEntity> findAllValidTokenByUser(long uid){
        return em.createQuery("""
                select t from RefreshTokenEntity t inner join t.user u
                where u.uid = :uid and (t.expired = false and t.revoked = false)
                """, RefreshTokenEntity.class)
                .setParameter("uid", uid)
                .getResultList();
    }

    public void save(RefreshTokenEntity token) {
        if (token.getId() == null) {
            em.persist(token);
        } else {
            em.merge(token);
        }
    }

    public void saveAll(List<RefreshTokenEntity> tokens) {
        tokens.forEach(this::save);
    }
}
