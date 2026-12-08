package com.group.save.services;

import com.group.save.dto.SettingRequestDto;
import com.group.save.dto.SettingResponseDto;
import com.group.save.entity.Setting;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.SettingMapper;
import com.group.save.repository.SettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SettingServiceImpl implements SettingService {

    private final SettingRepository settingRepository;
    private final SettingMapper settingMapper;
    private final FileStorageService fileStorageService;

    public SettingServiceImpl(
            SettingRepository settingRepository,
            SettingMapper settingMapper,
            FileStorageService fileStorageService
    ) {
        this.settingRepository = settingRepository;
        this.settingMapper = settingMapper;
        this.fileStorageService = fileStorageService;
    }

    // ============================================================
    // Création
    // ============================================================

    @Override
    @Transactional
    public SettingResponseDto createSetting(
            SettingRequestDto dto,
            MultipartFile logoFile
    ) throws IOException {

        validateSettingRequest(dto);

        if (logoFile == null || logoFile.isEmpty()) {
            throw new BadRequestException(
                    "Le logo est obligatoire."
            );
        }

        /*
         * Sauvegarde du logo.
         */
        String fileName =
                fileStorageService.saveFile(logoFile);

        /*
         * Création de l'entité.
         */
        Setting setting =
                settingMapper.toEntity(dto, fileName);

        Setting savedSetting =
                settingRepository.save(setting);

        return settingMapper.toDto(savedSetting);
    }

    // ============================================================
    // Lecture
    // ============================================================

    @Override
    public List<SettingResponseDto> getAllSetting() {
        return settingRepository.findAll()
                .stream()
                .map(settingMapper::toDto)
                .toList();
    }

    @Override
    public SettingResponseDto getSettingByPublicId(
            UUID publicId
    ) {
        Setting setting = findSettingByPublicId(publicId);

        return settingMapper.toDto(setting);
    }

    @Override
    public SettingResponseDto getLastSetting() {
        Setting setting = settingRepository
                .findTopByOrderByIdDesc()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Aucun paramètre trouvé."
                        )
                );

        return settingMapper.toDto(setting);
    }

    // ============================================================
    // Modification
    // ============================================================

    @Override
    @Transactional
    public SettingResponseDto updateSetting(
            UUID publicId,
            SettingRequestDto dto,
            MultipartFile logoFile
    ) throws IOException {

        validateSettingRequest(dto);

        /*
         * Récupérer le paramètre existant.
         */
        Setting setting =
                findSettingByPublicId(publicId);

        /*
         * Mise à jour des informations.
         */
        setting.setNameApp(dto.getNameApp());
        setting.setNameDev(dto.getNameDev());
        setting.setVersion(dto.getVersion());
        setting.setTheme(dto.getTheme());
        setting.setMenuTheme(dto.getMenuTheme());
        setting.setHeadTheme(dto.getHeadTheme());
        setting.setFootTheme(dto.getFootTheme());
        setting.setBodyTheme(dto.getBodyTheme());
        setting.setMenuTheme(dto.getMenuTheme());
        setting.setTextColor(dto.getTextColor());
        setting.setCurrency(dto.getCurrency());
        setting.setAddress(dto.getAddress());
        setting.setEmail(dto.getEmail());
        setting.setPhone(dto.getPhone());
        setting.setWidth(dto.getWidth());
        setting.setHeight(dto.getHeight());
        setting.setMaxDeposit(dto.getMaxDeposit());
        setting.setMaxSpaceRemove(dto.getMaxSpaceRemove());

        /*
         * Modification du logo uniquement si un nouveau
         * fichier a été envoyé.
         */
        if (logoFile != null && !logoFile.isEmpty()) {

            /*
             * On sauvegarde d'abord le nouveau logo.
             */
            String oldFileName = setting.getLogo();

            String newFileName =
                    fileStorageService.saveFile(logoFile);

            setting.setLogo(newFileName);

            /*
             * Sauvegarde de la modification.
             */
            Setting savedSetting =
                    settingRepository.save(setting);

            /*
             * Suppression de l'ancien logo uniquement après
             * avoir réussi à enregistrer le nouveau.
             */
            if (oldFileName != null
                    && !oldFileName.isBlank()) {

                fileStorageService.deleteFile(
                        oldFileName
                );
            }

            return settingMapper.toDto(savedSetting);
        }

        /*
         * Aucun nouveau logo :
         * on sauvegarde simplement les modifications.
         */
        Setting savedSetting =
                settingRepository.save(setting);

        return settingMapper.toDto(savedSetting);
    }

    // ============================================================
    // Suppression
    // ============================================================

    @Override
    @Transactional
    public void deleteSetting(UUID publicId) {

        Setting setting =
                findSettingByPublicId(publicId);

        /*
         * Supprimer le logo associé avant de supprimer
         * le paramètre.
         */
        if (setting.getLogo() != null
                && !setting.getLogo().isBlank()) {

            fileStorageService.deleteFile(
                    setting.getLogo()
            );
        }

        settingRepository.delete(setting);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateSettingRequest(
            SettingRequestDto dto
    ) {
        if (dto == null) {
            throw new BadRequestException(
                    "Les paramètres sont obligatoires."
            );
        }

        if (isBlank(dto.getNameApp())) {
            throw new BadRequestException(
                    "Le nom de l'application est obligatoire."
            );
        }

        if (isBlank(dto.getNameDev())) {
            throw new BadRequestException(
                    "Le nom du développeur est obligatoire."
            );
        }

        if (isBlank(dto.getVersion())) {
            throw new BadRequestException(
                    "La version est obligatoire."
            );
        }

        if (isBlank(dto.getTheme())) {
            throw new BadRequestException(
                    "Le thème est obligatoire."
            );
        }

        if (isBlank(dto.getBodyTheme())) {
            throw new BadRequestException(
                    "Le thème du corps est obligatoire."
            );
        }

        if (isBlank(dto.getTextColor())) {
            throw new BadRequestException(
                    "La couleur du texte est obligatoire."
            );
        }

        if (isBlank(dto.getCurrency())) {
            throw new BadRequestException(
                    "La devise est obligatoire."
            );
        }

        if (isBlank(dto.getAddress())) {
            throw new BadRequestException(
                    "L'adresse est obligatoire."
            );
        }

        if (isBlank(dto.getEmail())) {
            throw new BadRequestException(
                    "L'adresse email est obligatoire."
            );
        }

        if (isBlank(dto.getPhone())) {
            throw new BadRequestException(
                    "Le téléphone est obligatoire."
            );
        }

        if (dto.getWidth() == null) {
            throw new BadRequestException(
                    "La largeur est obligatoire."
            );
        }

        if (dto.getHeight() == null) {
            throw new BadRequestException(
                    "La hauteur est obligatoire."
            );
        }

        if (dto.getMaxDeposit() == null) {
            throw new BadRequestException(
                    "Le maximum du dépôt est obligatoire."
            );
        }

        if (dto.getMaxSpaceRemove() == null) {
            throw new BadRequestException(
                    "Le maximun de dépot à rétenir est obligatoire."
            );
        }
    }

    // ============================================================
    // Recherche
    // ============================================================

    private Setting findSettingByPublicId(
            UUID publicId
    ) {
        if (publicId == null) {
            throw new BadRequestException(
                    "L'identifiant public du paramètre "
                            + "est obligatoire."
            );
        }

        return settingRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paramètre introuvable."
                        )
                );
    }

    // ============================================================
    // Utilitaire
    // ============================================================

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}