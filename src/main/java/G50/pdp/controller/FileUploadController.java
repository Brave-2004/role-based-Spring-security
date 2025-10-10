package G50.pdp.controller;

import G50.pdp.dto.AttachmentDTO;
import G50.pdp.dto.FileUploadDTO;
import G50.pdp.entity.Attachment;
import G50.pdp.server.DataSource;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/file")
public class FileUploadController {
    private final DataSource dataSource;
    String BASE_FOLDER = "/home/superboy/IdeaProjects/security-spring/uploads";

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable("id") String id)  {
        Attachment attachment = Objects.requireNonNull(dataSource.getEntityManager().find(Attachment.class, id));
        Path path = Path.of(attachment.getPath());

        Resource resource = new FileSystemResource(path);


        ResponseEntity<Resource> resourceResponseEntity =  ResponseEntity
                .status(200)
                .header("Content-Disposition","attachment: filename\"%s\"".formatted(attachment.getOriginalFileName()))
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(resource);

        return resourceResponseEntity;

    }



    @PostMapping("/upload")
    public List<AttachmentDTO> uploadFile(@RequestParam(name = "image") MultipartFile image, @RequestParam(name = "homework") MultipartFile homework,
                                          @RequestParam(name = "data") String data) throws IOException {
        AttachmentDTO imageDTO = saveMultioartFile(image);
        AttachmentDTO homeworkDTO = saveMultioartFile(homework);


        return List.of(imageDTO, homeworkDTO);

    }

    private AttachmentDTO saveMultioartFile(MultipartFile image) throws IOException {
        EntityManager entityManager = dataSource.getEntityManager();
        String originalName = image.getOriginalFilename();
        long size = image.getSize();
        String contentType = image.getContentType();


        String[] strings = originalName.split("\\.");
        String extension = strings[strings.length - 1];


        String fileName = UUID.randomUUID().toString() + "." + extension;

        Path path = Paths.get(BASE_FOLDER + fileName);


        Files.copy(image.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
        entityManager.getTransaction().begin();
        Attachment attachment = new Attachment(
                null,
                originalName,
                contentType,
                size,
                path.toString()
        );


        entityManager.persist(attachment);
        entityManager.getTransaction().commit();


        return new AttachmentDTO(
                attachment.getId(),
                attachment.getOriginalFileName(),
                attachment.getContentType(),
                attachment.getSize(),
                attachment.getPath()
        );

    }
}
