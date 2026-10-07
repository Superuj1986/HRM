package com.hrm.kafka.consumer;

import com.hrm.events.ContractEvent;
import com.hrm.model.Notification;
import com.hrm.repository.NotificationRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class ContractConsumer {
    private final NotificationRepository notificationRepository;
    public ContractConsumer(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    @KafkaListener(topics = "contract-events",groupId = "contract-groups")
    public void createNotification(ContractEvent event){
        Notification notification = new Notification();
        notification.setEventType(event.getEventType());
        notification.setActorName(event.getActorName());
        notification.setSeverity(Notification.Severity.INFO);
        notification.setTimestamp(new Date());
        String message;
        if (event.getEventType() == null){
            message = "Thao tác không xác định";
            notification.setSeverity(Notification.Severity.WARNING);
        }else{
            switch (event.getEventType()){
                case "contract_created" -> {
                    message = String.format("Hợp đồng mới %s đã được thêm bởi %s.",event.getName(),event.getActorName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
                case "contract_updated" -> {
                    message = String.format("Hợp đồng mới %s đã được sửa bởi %s.",event.getName(),event.getActorName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
                case "contract_deleted" -> {
                    message = String.format("Hợp đồng mới %s đã được xóa bởi %s.",event.getName(),event.getActorName());
                    notification.setSeverity(Notification.Severity.WARNING);
                }
                default -> {
                    message = String.format("Thao tác %s trên hợp đồng %s.",event.getEventType(),event.getName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
            }
        }
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}
