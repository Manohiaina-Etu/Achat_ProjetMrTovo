package mg.entreprise.gestionachats;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
class GestionachatsApplicationTests {

    @org.springframework.beans.factory.annotation.Autowired
    jakarta.persistence.EntityManager em;

	@Test
	void contextLoads() {
	}

    @Test
    @org.springframework.transaction.annotation.Transactional(readOnly=true)
    void toutesLesTablesEtRelationsSontLisibles() {
        org.junit.jupiter.api.Assertions.assertEquals(38,em.getMetamodel().getEntities().size());
        for(var entity:em.getMetamodel().getEntities()) {
            var rows=em.createQuery("from "+entity.getName()).getResultList();
            for(var row:rows) {
                for(var attribute:entity.getSingularAttributes()) {
                    if(attribute.isAssociation()) {
                        var member=attribute.getJavaMember();
                        try {
                            Object related;
                            if(member instanceof java.lang.reflect.Field field) {field.setAccessible(true);related=field.get(row);}
                            else related=((java.lang.reflect.Method)member).invoke(row);
                            org.hibernate.Hibernate.initialize(related);
                        } catch(ReflectiveOperationException e) {throw new AssertionError(entity.getName(),e);}
                    }
                }
            }
        }
    }

}
