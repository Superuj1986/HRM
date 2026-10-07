package com.hrm.kafka.consumer;

import com.hrm.events.DepartmentDeletedEvent;
import com.hrm.events.EmployeeEvent;
import com.hrm.events.PositionDeletedEvent;
import com.hrm.model.Employee;
import com.hrm.model.Notification;
import com.hrm.repository.EmployeeRepository;
import com.hrm.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EmployeeConsumer {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeConsumer.class);
    private final EmployeeRepository employeeRepository;
    private final NotificationRepository notificationRepository;

    public EmployeeConsumer(EmployeeRepository employeeRepository, NotificationRepository notificationRepository) {
        this.employeeRepository = employeeRepository;
        this.notificationRepository = notificationRepository;
    }
    @KafkaListener(topics = "employee-events",groupId = "employee-service")
    public void createNotification(EmployeeEvent event){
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
            switch (event.getEventType()) {
                case "employee_created" -> {
                    message = String.format("Nhân viên mới %s đã được thêm bởi %s.", event.getName(), event.getActorName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
                case "employee_updated" -> {
                    message = String.format("Thông tin nhân viên %s được cập nhật bởi %s.", event.getName(), event.getActorName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
                case "employee_deleted" -> {
                    message = String.format("Nhân viên %s đã bị xóa bởi %s.", event.getName(), event.getActorName());
                    notification.setSeverity(Notification.Severity.WARNING);
                }
                default -> {
                    message = String.format("Thao tác %s trên nhân viên %s.", event.getEventType(), event.getName());
                    notification.setSeverity(Notification.Severity.INFO);
                }
            }
        }
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    @KafkaListener(topics = "position-events", groupId = "employee-service")
    public void handlePositionDeleted(PositionDeletedEvent event) {
        String positionId = event.getPositionId();
        logger.info("📥 EmployeeService nhận POSITION_DELETED: {}", positionId);

        List<Employee> employees = employeeRepository.findByPositionId(positionId);
        for (Employee emp : employees) {
            emp.setPositionId(null);
            emp.setPositionName(null);
            employeeRepository.save(emp);
            logger.info("✅ Đặt positionId = null cho employee {}", emp.getId());
        }
    }

    @KafkaListener(topics = "department-events", groupId = "employee-service")
    public void handleDepartmentDeleted(DepartmentDeletedEvent event) {
        String departmentId = event.getDepartmentId();
        logger.info("📥 EmployeeService nhận DEPARTMENT_DELETED: {}", departmentId);

        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        for (Employee emp : employees) {
            emp.setDepartmentId(null);
            emp.setDepartmentName(null);
            employeeRepository.save(emp);
            logger.info("✅ Đặt departmentId = null cho employee {}", emp.getId());
        }
    }
}