package com.freshstart.config;

import com.freshstart.model.*;
import com.freshstart.model.enums.BuildingType;
import com.freshstart.model.enums.GuideType;
import com.freshstart.model.enums.OnboardingStage;
import com.freshstart.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final OnboardingGuideRepository onboardingGuideRepository;
    private final ChecklistRepository checklistRepository;
    private final CampusLocationRepository campusLocationRepository;
    private final AcademicGuideRepository academicGuideRepository;
    private final ServiceDirectoryRepository serviceDirectoryRepository;
    private final CategoryRepository categoryRepository;
    private final FAQRepository faqRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AdminRepository adminRepository,
                      StudentRepository studentRepository,
                      OnboardingGuideRepository onboardingGuideRepository,
                      ChecklistRepository checklistRepository,
                      CampusLocationRepository campusLocationRepository,
                      AcademicGuideRepository academicGuideRepository,
                      ServiceDirectoryRepository serviceDirectoryRepository,
                      CategoryRepository categoryRepository,
                      FAQRepository faqRepository,
                      PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.onboardingGuideRepository = onboardingGuideRepository;
        this.checklistRepository = checklistRepository;
        this.campusLocationRepository = campusLocationRepository;
        this.academicGuideRepository = academicGuideRepository;
        this.serviceDirectoryRepository = serviceDirectoryRepository;
        this.categoryRepository = categoryRepository;
        this.faqRepository = faqRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminRepository.count() > 0) {
            return;
        }

        // 1. Seed Default Admin
        Admin admin = new Admin();
        admin.setFullName("Student Affairs Coordinator");
        admin.setEmail("admin@freshstart.edu.ng");
        admin.setPasswordHash(passwordEncoder.encode("Admin123!"));
        admin.setStaffCode("STF-001");
        admin.setAdminRole("CONTENT_VERIFIER");
        admin = adminRepository.save(admin);

        // 2. Seed Sample Fresher Student
        Student student = new Student();
        student.setFullName("Amina Okafor");
        student.setEmail("amina.okafor@student.edu.ng");
        student.setPasswordHash(passwordEncoder.encode("Student123!"));
        student.setMatricNumber("26CG034101");
        student.setDepartment("Computer Engineering");
        student.setLevel(100);
        student = studentRepository.save(student);

        // 3. Seed Onboarding Guides
        OnboardingGuide preResumption = new OnboardingGuide();
        preResumption.setTitle("Pre-Resumption Registration & Clearance");
        preResumption.setDescription("Essential steps every fresher must complete before arriving on campus.");
        preResumption.setStage(OnboardingStage.PRE_RESUMPTION);
        preResumption.setDefaultTasks(List.of(
                "Accept admission offer on the university portal",
                "Pay acceptance and tuition fees via official portal",
                "Upload O'Level results, birth certificate, and admission letter",
                "Complete medical fitness screening at the University Health Centre",
                "Print hostel allocation slip"
        ));
        preResumption.markVerified(admin.getUserId());
        preResumption = onboardingGuideRepository.save(preResumption);

        OnboardingGuide packingGuide = new OnboardingGuide();
        packingGuide.setTitle("Hostel & Campus Packing Reminders");
        packingGuide.setDescription("Recommended items for comfortable residence and academic work.");
        packingGuide.setStage(OnboardingStage.PACKING_LIST);
        packingGuide.setDefaultTasks(List.of(
                "6 passport photographs",
                "Original credentials and 4 photocopies in a file jacket",
                "Beddings, toiletries, and personal medications",
                "Laptop and extension box"
        ));
        packingGuide.markVerified(admin.getUserId());
        onboardingGuideRepository.save(packingGuide);

        // 4. Seed Initial Student Checklist
        Checklist checklist = new Checklist();
        checklist.setTitle("My Pre-Resumption Checklist");
        checklist.setStudent(student);
        checklist.setOnboardingGuide(preResumption);
        for (String task : preResumption.getDefaultTasks()) {
            ChecklistItem item = new ChecklistItem();
            item.setDescription(task);
            checklist.addItem(item);
        }
        checklist.getItems().get(0).markCompleted();
        checklistRepository.save(checklist);

        // 5. Seed Campus Locations
        CampusLocation library = new CampusLocation();
        library.setLocationName("Centre for Learning Resources (Main Library)");
        library.setDescription("Central university library with study carrels, e-library terminals, and reference collections.");
        library.setBuildingType(BuildingType.LIBRARY);
        library.setMapCoordinates("6.6718, 3.1581");
        library.markVerified(admin.getUserId());
        campusLocationRepository.save(library);

        CampusLocation healthCentre = new CampusLocation();
        healthCentre.setLocationName("University Medical & Health Centre");
        healthCentre.setDescription("24-hour student clinic handling fresher medical clearance and emergency care.");
        healthCentre.setBuildingType(BuildingType.HEALTH_CENTRE);
        healthCentre.setMapCoordinates("6.6702, 3.1594");
        healthCentre.markVerified(admin.getUserId());
        campusLocationRepository.save(healthCentre);

        CampusLocation lectureHall = new CampusLocation();
        lectureHall.setLocationName("College of Engineering Lecture Theatre (COLENG LT1)");
        lectureHall.setDescription("Main auditorium for 100-level engineering foundation lectures.");
        lectureHall.setBuildingType(BuildingType.LECTURE_HALL);
        lectureHall.setMapCoordinates("6.6731, 3.1570");
        lectureHall.markVerified(admin.getUserId());
        campusLocationRepository.save(lectureHall);

        // 6. Seed Academic Guides
        AcademicGuide gradingGuide = new AcademicGuide();
        gradingGuide.setTitle("Understanding the 5.0 CGPA Grading System");
        gradingGuide.setDescription("How course units, grade points (A=5 to F=0), and GPA/CGPA are calculated.");
        gradingGuide.setGuideType(GuideType.GRADING_SYSTEM);
        gradingGuide.setContent("Each course carries a credit unit load. Grade scores map as follows: 70-100 = A (5.0), 60-69 = B (4.0), 50-59 = C (3.0), 45-49 = D (2.0), 0-44 = F (0.0). Maintain strong performance from 100-level to protect your cumulative GPA.");
        gradingGuide.markVerified(admin.getUserId());
        academicGuideRepository.save(gradingGuide);

        AcademicGuide courseRegGuide = new AcademicGuide();
        courseRegGuide.setTitle("Step-by-Step Course Registration Guide");
        courseRegGuide.setDescription("How to select compulsory, elective, and general studies courses each semester.");
        courseRegGuide.setGuideType(GuideType.COURSE_REGISTRATION);
        courseRegGuide.setContent("Log into the student portal within the first two weeks of resumption, verify your departmental handbook course list, submit for Level Adviser approval, and print your signed Course Form.");
        courseRegGuide.markVerified(admin.getUserId());
        academicGuideRepository.save(courseRegGuide);

        // 7. Seed Service Directory
        ServiceDirectory studentAffairs = new ServiceDirectory();
        studentAffairs.setServiceName("Directorate of Student Affairs");
        studentAffairs.setDescription("Handles student welfare, hostel accommodation issues, ID cards, and orientation.");
        studentAffairs.setContactEmail("studentaffairs@university.edu.ng");
        studentAffairs.setContactPhone("+234-800-111-2222");
        studentAffairs.setOfficeLocation("Senate Building, Ground Floor, Wing B");
        studentAffairs.markVerified(admin.getUserId());
        serviceDirectoryRepository.save(studentAffairs);

        ServiceDirectory itHelpdesk = new ServiceDirectory();
        itHelpdesk.setServiceName("ICT & Student Portal Helpdesk");
        itHelpdesk.setDescription("Resolves student email activation, portal login issues, and campus Wi-Fi onboarding.");
        itHelpdesk.setContactEmail("helpdesk@university.edu.ng");
        itHelpdesk.setContactPhone("+234-800-333-4444");
        itHelpdesk.setOfficeLocation("CSIS Building, Room 104");
        itHelpdesk.markVerified(admin.getUserId());
        serviceDirectoryRepository.save(itHelpdesk);

        // 8. Seed Categories & FAQs
        Category regCategory = new Category();
        regCategory.setCategoryName("Registration & Fees");
        regCategory.setDescription("Questions about tuition payment, portal activation, and clearance.");
        regCategory = categoryRepository.save(regCategory);

        Category hostelCategory = new Category();
        hostelCategory.setCategoryName("Hostel & Campus Life");
        hostelCategory.setDescription("Questions about hall allocation, resumption dates, and campus facilities.");
        hostelCategory = categoryRepository.save(hostelCategory);

        FAQ faq1 = new FAQ();
        faq1.setQuestion("What documents do I need for physical clearance upon resumption?");
        faq1.setAnswer("Bring your JAMB Admission Letter, University Admission Letter, O'Level result printout, Birth Certificate, Medical Clearance Form, and fee payment receipts.");
        faq1.setCategory(regCategory);
        faq1.setTags(Set.of("clearance", "documents", "resumption"));
        faq1.markVerified(admin.getUserId());
        faqRepository.save(faq1);

        FAQ faq2 = new FAQ();
        faq2.setQuestion("How do I get my hostel room allocated?");
        faq2.setAnswer("Once tuition fees are confirmed on the portal, navigate to the Accommodation tab to select an available hall and print your allocation slip for the Hall Warden.");
        faq2.setCategory(hostelCategory);
        faq2.setTags(Set.of("hostel", "accommodation", "hall"));
        faq2.markVerified(admin.getUserId());
        faqRepository.save(faq2);
    }
}
