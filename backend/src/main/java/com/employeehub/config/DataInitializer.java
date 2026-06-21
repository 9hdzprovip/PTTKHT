package com.employeehub.config;

import com.employeehub.entity.*;
import com.employeehub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration @RequiredArgsConstructor
public class DataInitializer {
    private final DepartmentRepository departments; private final PositionRepository positions; private final EmployeeRepository employees;
    private final UserAccountRepository accounts; private final AttendanceMonthlyRepository attendance; private final BonusPenaltyRepository bonusPenalties;
    private final SalaryMonthlyRepository salaries; private final LeaveRequestRepository leaves; private final PasswordEncoder encoder;

    @Bean CommandLineRunner seedData(){ return args->{
        if(departments.count()>0) return;
        Department it=departments.save(Department.builder().departmentName("Phòng Công nghệ thông tin").description("Phát triển và bảo trì hệ thống").build());
        Department hr=departments.save(Department.builder().departmentName("Phòng Nhân sự").description("Quản lý nhân sự và tuyển dụng").build());
        Department acc=departments.save(Department.builder().departmentName("Phòng Kế toán").description("Quản lý tài chính và kế toán").build());
        Position staff=positions.save(Position.builder().positionName("Nhân viên").allowance(new BigDecimal("500000")).salaryCoefficient(new BigDecimal("1.0")).build());
        Position manager=positions.save(Position.builder().positionName("Trưởng phòng").allowance(new BigDecimal("2000000")).salaryCoefficient(new BigDecimal("1.5")).build());
        Position director=positions.save(Position.builder().positionName("Giám đốc").allowance(new BigDecimal("5000000")).salaryCoefficient(new BigDecimal("2.0")).build());
        Employee e1=saveEmp("NV001","Nguyễn Văn An","Nam","1990-05-15","0901234567","an.nguyen@demo.com",it,manager,"15000000","2020-01-15");
        Employee e2=saveEmp("NV002","Trần Thị Bình","Nữ","1992-08-20","0901234568","binh.tran@demo.com",it,staff,"10000000","2021-03-01");
        Employee e3=saveEmp("NV003","Lê Văn Cường","Nam","1988-12-10","0901234569","cuong.le@demo.com",hr,staff,"9000000","2022-06-01");
        Employee e4=saveEmp("NV004","Phạm Thị Dung","Nữ","1995-03-25","0901234570","dung.pham@demo.com",acc,staff,"9500000","2023-01-10");
        Employee e5=saveEmp("NV005","Hoàng Văn Em","Nam","1985-07-08","0901234571","em.hoang@demo.com",acc,director,"25000000","2018-09-01");
        accounts.save(UserAccount.builder().username("admin").email("admin@demo.com").password(encoder.encode("123456")).role(Role.ADMIN).enabled(true).build());
        accounts.save(UserAccount.builder().username("employee1").email("employee1@demo.com").password(encoder.encode("123456")).role(Role.EMPLOYEE).employee(e2).enabled(true).build());
        int month=LocalDate.now().getMonthValue(), year=LocalDate.now().getYear();
        leaves.save(LeaveRequest.builder().employee(e2).startDate(LocalDate.now().plusDays(5)).endDate(LocalDate.now().plusDays(6)).leaveType("ANNUAL").reason("Việc gia đình").status(LeaveStatus.PENDING).build());
        int[] working={22,21,22,20,22}; BigDecimal[] ot={new BigDecimal("12"),new BigDecimal("5"),new BigDecimal("2"),BigDecimal.ZERO,new BigDecimal("18")};
        List<Employee> all=List.of(e1,e2,e3,e4,e5);
        for(int i=0;i<all.size();i++) attendance.save(AttendanceMonthly.builder().employee(all.get(i)).month(month).year(year).standardWorkingDays(22).workingDays(working[i]).leaveDays(0).absentDays(22-working[i]).overtimeHours(ot[i]).build());
        bonusPenalties.save(BonusPenalty.builder().employee(e2).month(month).year(year).type(BonusType.BONUS).amount(new BigDecimal("1000000")).reason("Hoàn thành tốt công việc").build());
        bonusPenalties.save(BonusPenalty.builder().employee(e4).month(month).year(year).type(BonusType.PENALTY).amount(new BigDecimal("200000")).reason("Đi muộn nhiều lần").build());
        for(int i=0;i<all.size();i++) seedSalary(all.get(i),working[i],ot[i],month,year);
    }; }

    private Employee saveEmp(String code,String name,String gender,String birth,String phone,String email,Department d,Position p,String salary,String hire){
        return employees.save(Employee.builder().employeeCode(code).fullName(name).gender(gender).birthDate(LocalDate.parse(birth)).phone(phone).email(email).department(d).position(p).baseSalary(new BigDecimal(salary)).hireDate(LocalDate.parse(hire)).status(EmployeeStatus.ACTIVE).build());
    }
    private void seedSalary(Employee e,int working,BigDecimal ot,int month,int year){
        BigDecimal base=e.getBaseSalary(), allowance=e.getPosition().getAllowance(), daily=base.divide(new BigDecimal("22"),8,RoundingMode.HALF_UP), hourly=daily.divide(new BigDecimal("8"),8,RoundingMode.HALF_UP);
        BigDecimal ws=daily.multiply(BigDecimal.valueOf(working)).setScale(0,RoundingMode.HALF_UP), os=hourly.multiply(ot).multiply(new BigDecimal("1.5")).setScale(0,RoundingMode.HALF_UP);
        BigDecimal bonus=e.getEmployeeCode().equals("NV002")?new BigDecimal("1000000"):BigDecimal.ZERO, penalty=e.getEmployeeCode().equals("NV004")?new BigDecimal("200000"):BigDecimal.ZERO;
        salaries.save(SalaryMonthly.builder().employee(e).month(month).year(year).baseSalary(base).allowance(allowance).bonusTotal(bonus).penaltyTotal(penalty).workingSalary(ws).overtimeSalary(os).finalSalary(ws.add(allowance).add(os).add(bonus).subtract(penalty)).calculatedAt(LocalDateTime.now()).build());
    }
}
