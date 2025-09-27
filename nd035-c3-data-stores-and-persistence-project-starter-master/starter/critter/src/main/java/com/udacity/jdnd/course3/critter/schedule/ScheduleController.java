package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.Service.ScheduleService;
import com.udacity.jdnd.course3.critter.entities.Schedule;
import com.udacity.jdnd.course3.critter.entities.Pet;
import com.udacity.jdnd.course3.critter.entities.Employee;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles web requests related to Schedules.
 */
@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    private ScheduleDTO scheduleToDto(Schedule schedule) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setId(schedule.getId());
        dto.setDate(schedule.getDate());
        dto.setActivities(schedule.getActivities());
        dto.setEmployeeIds(extractIds(schedule.getEmployees(), Employee::getId));
        dto.setPetIds(extractIds(schedule.getPets(), Pet::getId));
        return dto;
    }

    private <T> List<Long> extractIds(java.util.Collection<T> collection, java.util.function.Function<T, Long> mapper) {
        return (collection == null)
                ? java.util.Collections.emptyList()
                : collection.stream().map(mapper).collect(Collectors.toList());
    }


    private Schedule dtoToSchedule(ScheduleDTO dto) {
        Schedule schedule = new Schedule();
        schedule.setDate(dto.getDate());
        schedule.setActivities(dto.getActivities());
        return schedule;
    }

    @PostMapping
    public ScheduleDTO createSchedule(@RequestBody ScheduleDTO schedule_DTO) {
        Schedule schedule = dtoToSchedule(schedule_DTO);
        Schedule saved = scheduleService.storeSchedule(schedule, schedule_DTO.getEmployeeIds(), schedule_DTO.getPetIds());
        return scheduleToDto(saved);
    }

    @GetMapping
    public List<ScheduleDTO> getAllSchedules() {
        return scheduleService.findAllSchedules()
                .stream()
                .map(this::scheduleToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/pet/{petId}")
    public List<ScheduleDTO> getScheduleForPet(@PathVariable long petId) {
        return scheduleService.findAllSchedulesForPet(petId)
                .stream()
                .map(this::scheduleToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/employee/{employeeId}")
    public List<ScheduleDTO> getScheduleForEmployee(@PathVariable long employeeId){
        return scheduleService.findAllSchedulesForEmployee(employeeId)
                .stream()
                .map(this::scheduleToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/customer/{customerId}")
    public List<ScheduleDTO> getScheduleForCustomer(@PathVariable long customerId){
        return scheduleService.findAllSchedulesForCustomer(customerId)
                .stream()
                .map(this::scheduleToDto)
                .collect(Collectors.toList()); }

}
