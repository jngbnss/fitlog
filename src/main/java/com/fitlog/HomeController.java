package com.fitlog;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final WorkoutService workoutService;

    @GetMapping("/")
    public String calendar(
            @RequestParam(required = false) String month,
            Model model
    ) {
        YearMonth selectedMonth = month == null || month.isBlank()
                ? YearMonth.now()
                : YearMonth.parse(month);
        Map<LocalDate, WorkoutSession> sessionsByDate = getSessionsByDate();

        model.addAttribute("calendarDays", createCalendarDays(selectedMonth, sessionsByDate));
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("previousMonth", selectedMonth.minusMonths(1));
        model.addAttribute("nextMonth", selectedMonth.plusMonths(1));
        return "index";
    }

    @GetMapping("/workouts")
    public String workoutForm(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            Model model
    ) {
        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedSession", workoutService.findByDate(date).orElse(null));
        model.addAttribute("categories", WorkoutCategory.values());
        return "workout-form";
    }

    @PostMapping("/workouts")
    public String createWorkout(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workoutDate,
            @RequestParam List<WorkoutCategory> category,
            @RequestParam List<String> exerciseName,
            @RequestParam(required = false) List<String> setNumber,
            @RequestParam(required = false) List<String> weight,
            @RequestParam(required = false) List<String> reps,
            @RequestParam(required = false) List<String> cardioMinutes,
            @RequestParam(required = false) List<String> cardioDistanceKm,
            @RequestParam(required = false) String memo,
            RedirectAttributes redirectAttributes
    ) {
        WorkoutSession session = workoutService.findByDate(workoutDate).orElseGet(() -> {
            WorkoutSession newSession = new WorkoutSession();
            newSession.setWorkoutDate(workoutDate);
            return newSession;
        });
        session.setMemo(memo);

        for (int i = 0; i < exerciseName.size(); i++) {
            if (exerciseName.get(i) == null || exerciseName.get(i).isBlank()) {
                continue;
            }

            WorkoutEntry entry = new WorkoutEntry();
            entry.setCategory(category.get(i));
            entry.setExerciseName(exerciseName.get(i));
            entry.setCardioMinutes(toInteger(getValue(cardioMinutes, i)));
            entry.setCardioDistanceKm(toDouble(getValue(cardioDistanceKm, i)));

            Double rowWeight = toDouble(getValue(weight, i));
            Integer rowReps = toInteger(getValue(reps, i));
            if (rowWeight != null && rowReps != null) {
                WorkoutSet workoutSet = new WorkoutSet();
                Integer rowSetNumber = toInteger(getValue(setNumber, i));
                workoutSet.setSetNumber(rowSetNumber == null ? 1 : rowSetNumber);
                workoutSet.setWeight(rowWeight);
                workoutSet.setReps(rowReps);
                entry.getSets().add(workoutSet);
            }

            session.getEntries().add(entry);
        }

        workoutService.save(session);
        redirectAttributes.addFlashAttribute("message", "운동 기록이 저장되었습니다.");
        return "redirect:/workouts?date=" + workoutDate;
    }

    @GetMapping("/records")
    public String records(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            Model model
    ) {
        LocalDate weekStart = startDate == null
                ? LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : startDate;

        model.addAttribute("weekStart", weekStart);
        model.addAttribute("weekEnd", weekStart.plusDays(6));
        model.addAttribute("previousWeek", weekStart.minusWeeks(1));
        model.addAttribute("nextWeek", weekStart.plusWeeks(1));
        model.addAttribute("summaries", workoutService.getWeeklyCategorySummary(weekStart));
        return "records";
    }

    private Map<LocalDate, WorkoutSession> getSessionsByDate() {
        return workoutService.findAll().stream()
                .collect(Collectors.toMap(
                        WorkoutSession::getWorkoutDate,
                        Function.identity(),
                        (first, second) -> first
                ));
    }

    private List<CalendarDay> createCalendarDays(
            YearMonth selectedMonth,
            Map<LocalDate, WorkoutSession> sessionsByDate
    ) {
        List<CalendarDay> days = new ArrayList<>();
        LocalDate firstDay = selectedMonth.atDay(1);
        int leadingBlankDays = firstDay.getDayOfWeek().getValue() % 7;

        for (int i = 0; i < leadingBlankDays; i++) {
            days.add(new CalendarDay(null, 0, 0.0));
        }

        for (int day = 1; day <= selectedMonth.lengthOfMonth(); day++) {
            LocalDate date = selectedMonth.atDay(day);
            WorkoutSession session = sessionsByDate.get(date);
            int entryCount = session == null ? 0 : session.getEntries().size();
            double totalVolume = session == null ? 0.0 : session.getTotalVolume();
            days.add(new CalendarDay(date, entryCount, totalVolume));
        }

        return days;
    }

    private <T> T getValue(List<T> values, int index) {
        if (values == null || index >= values.size()) {
            return null;
        }

        return values.get(index);
    }

    private Integer toInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Integer.valueOf(value);
    }

    private Double toDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Double.valueOf(value);
    }

    public record CalendarDay(LocalDate date, int entryCount, double totalVolume) {
    }
}
