package com.smartfactory.backend.machine;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service-Klasse für die Geschäftslogik der Maschinenverwaltung.
 *
 * Kapselt den Datenbankzugriff über das MachineRepository und wird
 * vom REST Controller verwendet.
 */
@Service
public class MachineService {

    private final MachineRepository machineRepository;

    public MachineService(MachineRepository machineRepository) {
        this.machineRepository = machineRepository;
    }

    /**
     * Lädt alle gespeicherten Maschinen aus der Datenbank.
     *
     * @return Liste aller Maschinen
     */
    public List<Machine> getAllMachines() {
        return machineRepository.findAll();
    }

    /**
     * Speichert eine neue Maschine in der Datenbank.
     *
     * @param machine Neue Maschine
     * @return Gespeicherte Maschine
     */
    public Machine createMachine(Machine machine) {
        return machineRepository.save(machine);
    }

    /**
     * Aktualisiert die Stammdaten einer bestehenden Maschine.
     *
     * Vor dem Speichern wird geprüft, ob die Maschine existiert.
     *
     * @param id ID der Maschine
     * @param updatedMachine Neue Maschinendaten
     * @return Aktualisierte Maschine
     */
    public Machine updateMachine(Long id, Machine updatedMachine) {

        Machine existingMachine = machineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Machine not found"));

        existingMachine.setName(updatedMachine.getName());
        existingMachine.setLocation(updatedMachine.getLocation());
        existingMachine.setStatus(updatedMachine.getStatus());

        return machineRepository.save(existingMachine);
    }

    /**
     * Löscht eine Maschine anhand ihrer ID.
     *
     * @param id ID der zu löschenden Maschine
     */
    public void deleteMachine(Long id) {

        machineRepository.deleteById(id);

    }
}