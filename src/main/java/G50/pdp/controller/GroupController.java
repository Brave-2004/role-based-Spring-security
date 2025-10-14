package G50.pdp.controller;

import G50.pdp.entity.Group;
import G50.pdp.exceptions.GroupAlreadyExistException;
import G50.pdp.exceptions.GroupNotFoundException;
import G50.pdp.server.DataSource;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/group")
public class GroupController {
    private final DataSource dataSource;

    public GroupController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping
    public List<Group> getGroups() {
        EntityManager entityManager = dataSource.getEntityManager();
        return entityManager.createQuery("from groups", Group.class).getResultList();

    }

    @GetMapping("/{id}")
    public Group readById(@PathVariable("id") Integer id) throws GroupNotFoundException {
        Group group = dataSource.getEntityManager().find(Group.class, id);
        if (Objects.isNull(group))
            throw new GroupNotFoundException(id,HttpStatus.NOT_FOUND);


        return group;
    }

    @PostMapping
    public Group createGroup(@RequestBody Group group) {
        EntityManager entityManager = dataSource.getEntityManager();
        entityManager.getTransaction().begin();
        List<Group> groups = entityManager.createQuery("from groups where name = :name", Group.class).setParameter("name", group.getName())
                .getResultList();
        if (!groups.isEmpty()) {
            throw new GroupAlreadyExistException(groups.get(0).getName(),HttpStatus.CONFLICT);
        }
        entityManager.persist(group);
        entityManager.getTransaction().commit();
        return group;
    }


}
