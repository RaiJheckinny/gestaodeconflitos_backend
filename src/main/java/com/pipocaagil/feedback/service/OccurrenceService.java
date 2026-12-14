package com.pipocaagil.feedback.service;

import com.pipocaagil.feedback.notification.Notification;
import com.pipocaagil.feedback.occurrences.File;
import com.pipocaagil.feedback.occurrences.Occurrence;
import com.pipocaagil.feedback.occurrences.dto.*;
import com.pipocaagil.feedback.repository.FileRepository;
import com.pipocaagil.feedback.repository.OccurrenceRepository;
import com.pipocaagil.feedback.repository.UserRepository;
import com.pipocaagil.feedback.security.Role;
import com.pipocaagil.feedback.security.RoleName;
import com.pipocaagil.feedback.users.User;
import com.pipocaagil.feedback.users.dto.CreateUserDto;
import com.pipocaagil.feedback.users.dto.EmailUserDTO;
import com.pipocaagil.feedback.users.dto.LoginUserDto;
import com.pipocaagil.feedback.users.dto.NotificationUUIDDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
public class OccurrenceService {
    @Autowired
    private OccurrenceRepository occurrenceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileRepository fileRepository;

    // Cria um novo ocorrencia com os dados fornecidos
    @Transactional
    public RecoveryUUIDDto createOccurrence(CreateOccurrenceDto createOccurrenceDto) {

        Occurrence occurrence = Occurrence.builder()
                .status(List.of(DateStatus.builder().name(DateStatusName.Rascunho).date(dateNow()).build()))
                .dateEvent(createOccurrenceDto.dateEvent())
                .location(createOccurrenceDto.location())
                .numberConflit(1)
                .involvedEmployee(createOccurrenceDto.involvedEmployee())
                .description(createOccurrenceDto.description())
                .user(userRepository.findByEmail(createOccurrenceDto.email()).orElse(null))
                .title(createOccurrenceDto.title())
                .build();

        if (createOccurrenceDto.protocol() != null) {
            occurrence.setProtocol(createOccurrenceDto.protocol());
        }

        Occurrence savedOccurrence = occurrenceRepository.save(occurrence);

        // Se estiver atualizando uma ocorrência já existente, remove anexos antigos antes de salvar os novos
        if (createOccurrenceDto.protocol() != null) {
            fileRepository.deleteByOccurrence(savedOccurrence); // ou limpe pela ocorrência se existir método no repository
        }

        List<FileDTO> incomingFiles = createOccurrenceDto.listFile();
        if (incomingFiles != null && !incomingFiles.isEmpty()) {
            List<File> files = incomingFiles.stream()
                    .filter(fileDto -> fileDto.urlFile() != null && !fileDto.urlFile().isBlank())
                    .map(fileDto -> File.builder()
                            .urlFile(fileDto.urlFile())
                            .urlName(fileDto.urlName())
                            .occurrence(savedOccurrence)
                            .build())
                    .toList();

            fileRepository.saveAll(files);
        }

        return new RecoveryUUIDDto(savedOccurrence.getProtocol());
    }

    // Pega uma list das ocorrencias do usuario que passou o email
    public List<RecoveryOccurrenceDto> getOccurrenceAll(String email) {

        List<Occurrence> occurrences = occurrenceRepository.findByUserEmailOrderByStatusDateDesc(email);

        return occurrences.stream()
                .map(RecoveryOccurrenceDto::new)
                .toList();
    }

    //Pega a Ocorrencia mais recente cadastrada no banco
    public Occurrence getOccurrenceRecent(EmailUserDTO emailUserDTO){
        return occurrenceRepository.findFirstByUserEmailOrderByStatusDateDesc(emailUserDTO.email()).orElseThrow(() -> new RuntimeException("O usuario nao foi encontrado"));
    }

    public Occurrence getOccurrenceUUid(UuidOccurrenceDto uuidOccurrenceDtoDTO) {
        return occurrenceRepository.findByProtocol(uuidOccurrenceDtoDTO.protocol())
                .orElseThrow(() -> new RuntimeException("Ocorrência não encontrada com o protocolo informado."));
    }

    public LocalDateTime dateNow(){
        return LocalDateTime.now().minusHours(3);
    }

    public void updateOcurrenceAnalise(UuidOccurrenceDto protocolo) {
        Occurrence occurrence = getOccurrenceUUid(protocolo);

        occurrence.getStatus().add(
                DateStatus.builder()
                        .name(DateStatusName.Aguardando_mediação)
                        .date(dateNow())
                        .build()
        );

        List<User> users = userRepository.findDistinctByRolesName(RoleName.ROLE_ADMINISTRATOR);

        users.sort(Comparator.comparingInt(user ->
                user.getList_mediation() == null ? 0 : user.getList_mediation().size()
        ));

        // Seleciona o usuário que receberá a ocorrência
        User mediator = users.get(0);

        // Vincula a ocorrência ao mediador
        occurrence.setUser_mediation(mediator);

        // Cria a notificação para o mesmo mediador
        Notification notification = Notification.builder()
                .occurenceProtocol(occurrence.getProtocol())
                .title(occurrence.getTitle())
                .descrition(occurrence.getDescription())
                .date(dateNow())
                .user(mediator)
                .sent(false)
                .sentStartup(false)
                .build();

        mediator.getNotification().add(0, notification);

        occurrenceRepository.save(occurrence);
    }

    public void upadatNumberConflit (NumberConflitDTO numberConflit){
        Occurrence occurrence = occurrenceRepository.findByProtocol(numberConflit.id()).orElse(null);
        occurrence.setNumberConflit(numberConflit.numberConflit());
        occurrenceRepository.save(occurrence);
    }
}
