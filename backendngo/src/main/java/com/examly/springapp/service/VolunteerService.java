package com.examly.springapp.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.examly.springapp.model.ApplicationEntity;
import com.examly.springapp.model.ProgressEntity;
import com.examly.springapp.model.VolunteerEntity;
import com.examly.springapp.repository.EventRepository;
import com.examly.springapp.repository.NgoRepository;
import com.examly.springapp.repository.ProgressRepository;
import com.examly.springapp.repository.VolunteerRepository;
import com.examly.springapp.repository.applicationsrepository;

@Service
public class VolunteerService {
    @Autowired
    VolunteerRepository repository;
    @Autowired
    ProgressRepository progressrepository;
    @Autowired
    EventRepository eventrepository;
    @Autowired
    NgoRepository ngorepository;
    @Autowired
    applicationsrepository applyrepo;

    public ResponseEntity<String> volunteerRegister(VolunteerEntity data) {
        if (repository.existsByEmail(data.getEmail())) {
            return new ResponseEntity<>("User already exists", HttpStatus.CONFLICT);
        } else {
            repository.save(data);
            return new ResponseEntity<>("Register Successfully", HttpStatus.OK);
        }

    }

    public ResponseEntity<Boolean> volunteerLogin(String email, String password, HttpSession session) {
        if (repository.existsByEmail(email)) {
            VolunteerEntity vol = repository.findByEmail(email);
            if (password.equals(repository.fetchPassword(email))) {
                session.setAttribute("volunteerid", vol.getId());
                ;

                return new ResponseEntity<>(true, HttpStatus.OK);
            } else

                return new ResponseEntity<>(false, HttpStatus.UNAUTHORIZED);

        } else {
            return new ResponseEntity<>(false, HttpStatus.NOT_FOUND);
        }

    }

    public ResponseEntity<String> profileUpdate(int id, String availability) {
        Optional<VolunteerEntity> volunteer = repository.findById(id);
        if (volunteer.isPresent()) {
            VolunteerEntity obj = volunteer.get();
            obj.setAvailability(availability);
            repository.save(obj);
            return new ResponseEntity<>("Updated Suceesfully", HttpStatus.OK);
        } else
            return new ResponseEntity<>("Volunteer does not exists", HttpStatus.NOT_FOUND);
    }

    public ResponseEntity<String> profileUpdateSkills(int id, String skills) {
        Optional<VolunteerEntity> volunteer = repository.findById(id);
        if (volunteer.isPresent()) {
            VolunteerEntity obj = volunteer.get();
            obj.setSkills(skills);
            repository.save(obj);
            return new ResponseEntity<>("Updated Suceesfully", HttpStatus.OK);
        } else
            return new ResponseEntity<>("Volunteer does not exists", HttpStatus.NOT_FOUND);
    }

    public List<VolunteerEntity> getAllvolunteer() {
        return repository.findAll();
    }

    public ResponseEntity<String> updateApprovalStatus(int volid, String status) {
        Optional<VolunteerEntity> volunteers = repository.findById(volid);
        if (volunteers.isPresent()) {
            VolunteerEntity volunteer = volunteers.get();
            volunteer.setApprovalstatus(status);
            repository.save(volunteer);
            if (status.equalsIgnoreCase("Approved"))
                return new ResponseEntity<>("Approved succesfully", HttpStatus.OK);
            else
                return new ResponseEntity<>("Volunteer rejected", HttpStatus.OK);
        } else
            return new ResponseEntity<>("Volunteer does not exist", HttpStatus.NOT_FOUND);
    }

    public Object generateCertificate(int applyid) throws Exception {
        Optional<ApplicationEntity> progress = applyrepo.findById(applyid);
        String eventname = "";
        String volname = "";
        String ngoname = "";
        if (progress.isPresent()) {
            ApplicationEntity pro = progress.get();
            int eventid = pro.getEventId();
            eventname = eventrepository.getEventname(eventid);
            VolunteerEntity vol = pro.getVolunteer();
            int volid = vol.getId();
            volname = repository.getVolunteername(volid);
            int ngoid = pro.getNgoid();
            ngoname = ngorepository.getNgoName(ngoid);

        }
        try (PDDocument document = new PDDocument()) {
            PDRectangle customSize = new PDRectangle(500, 400);
            PDPage page = new PDPage(customSize);
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {

                // ===== Draw a colored border =====
                contentStream.setStrokingColor(255, 0, 255); // Blue border (RGB)
                contentStream.setLineWidth(4);
                contentStream.addRect(20, 20, page.getMediaBox().getWidth() - 40, page.getMediaBox().getHeight() - 40);
                contentStream.stroke();

                // ===== NGO Name (top center) =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD_OBLIQUE, 20);
                contentStream.newLineAtOffset(160, 360);
                contentStream.showText(ngoname);
                contentStream.endText();

                // ===== Title =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 28);
                contentStream.newLineAtOffset(110, 310);
                contentStream.showText("Certificate of Participation");
                contentStream.endText();

                // ===== Subtitle =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 16);
                contentStream.newLineAtOffset(170, 270);
                contentStream.showText("This is to certify that");
                contentStream.endText();

                // ===== Volunteer Name (highlighted) =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.TIMES_BOLD, 24);
                contentStream.newLineAtOffset(190, 240);
                contentStream.showText(volname);
                contentStream.endText();

                // ===== Event name =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 16);
                contentStream.newLineAtOffset(90, 210);
                contentStream.showText("has successfully volunteered in the event: ");

                contentStream.endText();
                // Sentence
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 16);
                contentStream.newLineAtOffset(90, 210);
                contentStream.showText("has successfully volunteered in the event:");
                contentStream.endText();

                // Event name (bold, below)
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
                contentStream.newLineAtOffset(190, 185); // moved down by ~25
                contentStream.showText(eventname);
                contentStream.endText();

                // ===== Date =====
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 14);
                contentStream.newLineAtOffset(350, 150);
                contentStream.showText("Date: " + java.time.LocalDate.now());
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.newLineAtOffset(100, 80);
                contentStream.showText("Authorized Signature");
                contentStream.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Error while generating PDF with PDFBox", e);
        }
    }

    public String deleteData(int volId) {
        if (repository.existsById(volId)) {
            repository.deleteById(volId);
            return "Deleted successfully;";
        } else {
            return volId + "Data not found;";

        }
    }

    public ResponseEntity<?> getNameOfVolunteer(String email, HttpSession session) {
        VolunteerEntity vol = repository.findByEmail(email);
        session.setAttribute("volid", vol.getId());
        return new ResponseEntity<>(vol.getName(), HttpStatus.OK);
    }

}

// conflict- user already exists
// not_found -user does not exists
// unauthorized password mismatch

// public class VolunteerService {

// }
