package mg.entreprise.gestionachats.repository.notification;

import mg.entreprise.gestionachats.entity.notification.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
