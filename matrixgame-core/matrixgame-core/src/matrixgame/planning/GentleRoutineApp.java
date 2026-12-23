package matrixgame.planning;

import static matrixgame.planning.GentleRoutine.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Instant;
import java.util.ArrayList;
import java.nio.file.Files;
import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Local, low-pressure desktop UI for choosing one small routine at a time. */
public final class GentleRoutineApp {
    private final JFrame frame = new JFrame("Matrixgame | Sanfte Fokus-Routinen");
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();
    private final JList<Task> taskList = new JList<>(listModel);
    private final JTextArea details = new JTextArea();
    private final JLabel status = new JLabel("Du entscheidest das Tempo. Pause und Überspringen sind normale Optionen.");
    private final JLabel timerLabel = new JLabel("Fokuszeit: pausiert");
    private final Timer pulse = new Timer(1000, event -> tick());
    private String activeTaskId;
    private int elapsedSeconds;

    private GentleRoutineApp() {
        buildWindow();
        loadTasks();
        refresh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GentleRoutineApp().frame.setVisible(true));
    }

    private void buildWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(760, 560));
        frame.setSize(900, 650);
        frame.setLocationByPlatform(true);

        JLabel heading = new JLabel("Ein kleiner Schritt reicht für den Anfang.");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 21f));
        JLabel subtitle = new JLabel("Keine Streaks, keine Strafen, keine Töne und keine Hintergrund-Erinnerungen.");

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 6));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        header.add(heading);
        header.add(subtitle);

        taskList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        taskList.setVisibleRowCount(12);
        taskList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                if (value instanceof Task task) {
                    label.setText(task.status().label() + "   ·   " + task.title()
                            + "   ·   " + task.timeboxMinutes() + " min   ·   " + task.category().label());
                }
                label.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
                return label;
            }
        });
        taskList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) showDetails();
        });
        JScrollPane listScroll = new JScrollPane(taskList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Deine Liste (du kannst Aufgaben entfernen)"));

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(details.getFont().deriveFont(14f));
        details.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane detailScroll = new JScrollPane(details);
        detailScroll.setBorder(BorderFactory.createTitledBorder("Kontext und sichtbares Fertig-Kriterium"));

        JPanel center = new JPanel(new GridLayout(1, 2, 10, 0));
        center.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        center.add(listScroll);
        center.add(detailScroll);

        JButton add = button("Aufgabe hinzufügen", this::addTask);
        JButton suggest = button("Kleinen Schritt vorschlagen", this::suggestSmallStep);
        JButton start = button("Fokuszeit starten", this::startFocus);
        JButton pause = button("Pause", this::pauseFocus);
        JButton done = button("Als erledigt markieren", this::completeTask);
        JButton skip = button("Für jetzt überspringen", this::skipTask);
        JButton returnTask = button("Zur Liste zurückholen", this::bringBackTask);
        JButton revise = button("Prognose ändern", this::reviseForecast);
        JButton remove = button("Aus Liste entfernen", this::removeTask);

        JPanel actions = new JPanel(new GridLayout(0, 3, 8, 8));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));
        actions.add(add); actions.add(suggest); actions.add(start);
        actions.add(pause); actions.add(done); actions.add(skip);
        actions.add(returnTask); actions.add(revise); actions.add(remove);

        JPanel footer = new JPanel(new GridLayout(0, 1, 0, 4));
        footer.setBorder(BorderFactory.createEmptyBorder(2, 16, 14, 16));
        footer.add(timerLabel);
        footer.add(status);
        footer.add(new JLabel("Nur lokal gespeichert. Die App sendet nichts, importiert keine Dateien und nimmt keine medizinischen Änderungen vor."));

        frame.add(header, BorderLayout.NORTH);
        frame.add(center, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(actions, BorderLayout.NORTH);
        south.add(footer, BorderLayout.SOUTH);
        frame.add(south, BorderLayout.SOUTH);
    }

    private JButton button(String text, Runnable action) {
        JButton result = new JButton(text);
        result.addActionListener(event -> action.run());
        return result;
    }

    private void loadTasks() {
        try {
            var path = GentleRoutineStore.defaultPath();
            boolean hasSavedList = Files.exists(path);
            for (Task task : GentleRoutineStore.load(path)) listModel.addElement(task);
            if (listModel.isEmpty() && !hasSavedList) addExamples();
        } catch (Exception ex) {
            addExamples();
            status.setText("Die lokale Datei konnte nicht gelesen werden; Beispiele bleiben sichtbar. " + ex.getMessage());
        }
    }

    private void addExamples() {
        Instant now = Instant.now();
        listModel.addElement(Task.create("example-work", "Eine kleine Arbeitsaufgabe auswählen",
                "Was ist gerade verfügbar?", "Ein einzelner nächster Schritt ist klar.",
                Category.WORK, 10, null, "", now));
        listModel.addElement(Task.create("example-admin", "Eine kleine Organisationsaufgabe auswählen",
                "Kalender, Nachricht oder Liste - nur falls heute passend.", "Eine konkrete nächste Aktion ist notiert.",
                Category.ADMIN, 5, null, "", now));
        listModel.addElement(Task.create("example-move", "Eine passende Bewegung oder Pause auswählen",
                "Die eigene Tagesform entscheidet.", "Eine passende Option wurde gewählt.",
                Category.MOVEMENT, 5, null, "", now));
        listModel.addElement(Task.create("example-play", "Eine Lern- oder Spielaktivität auswählen",
                "Ein kleiner, frei gewählter Einstieg.", "Die selbst gewählte Zeit ist genutzt oder bewusst beendet.",
                Category.LEARNING, 10, null, "", now));
        taskList.setSelectedIndex(0);
        status.setText("Die vier Zeilen sind Beispiele, keine Vorgaben. Du kannst sie ändern oder entfernen.");
    }

    private void addTask() {
        JTextField title = new JTextField();
        JTextArea context = new JTextArea(2, 24);
        JTextArea doneMeans = new JTextArea(2, 24);
        JComboBox<Category> category = new JComboBox<>(Category.values());
        JSpinner timebox = new JSpinner(new SpinnerNumberModel(10, 1, 1440, 5));
        JTextField probability = new JTextField();
        JTextField basis = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 7, 6));
        form.add(new JLabel("Aufgabe / kleiner Schritt")); form.add(title);
        form.add(new JLabel("Kontext (optional)")); form.add(new JScrollPane(context));
        form.add(new JLabel("Woran erkennst du 'fertig'?")); form.add(new JScrollPane(doneMeans));
        form.add(new JLabel("Bereich")); form.add(category);
        form.add(new JLabel("Zeitbox in Minuten")); form.add(timebox);
        form.add(new JLabel("Erfolgsprognose in % (optional)")); form.add(probability);
        form.add(new JLabel("Grund für die Prognose (optional)")); form.add(basis);
        int answer = JOptionPane.showConfirmDialog(frame, form, "Eine kleine Aufgabe anlegen",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            String titleText = title.getText().strip();
            String doneText = doneMeans.getText().strip();
            if (titleText.isBlank() || doneText.isBlank()) throw new IllegalArgumentException("Bitte Aufgabe und Fertig-Kriterium eintragen.");
            Double p = null;
            if (!probability.getText().isBlank()) {
                p = Double.parseDouble(probability.getText().strip()) / 100.0;
                if (basis.getText().isBlank()) throw new IllegalArgumentException("Eine Prognose braucht kurz ihren Grund.");
            }
            Task task = Task.create(UUID.randomUUID().toString(), titleText, context.getText(), doneText,
                    (Category) category.getSelectedItem(), (Integer) timebox.getValue(), p,
                    basis.getText().strip(), Instant.now());
            listModel.addElement(task);
            taskList.setSelectedIndex(listModel.size() - 1);
            save();
            status.setText("Aufgabe hinzugefügt. Die Prognose ist freiwillig und kann später angepasst werden.");
        } catch (IllegalArgumentException ex) {
            status.setText("Noch nicht gespeichert: " + ex.getMessage());
        }
    }

    private void suggestSmallStep() {
        Task best = null;
        for (int i = 0; i < listModel.size(); i++) {
            Task task = listModel.get(i);
            if (task.status() == Status.READY && (best == null || task.timeboxMinutes() < best.timeboxMinutes())) best = task;
        }
        if (best == null) {
            status.setText("Es gibt gerade keinen offenen Vorschlag. Du kannst pausieren oder eine Aufgabe ergänzen.");
            return;
        }
        taskList.setSelectedValue(best, true);
        status.setText("Vorschlag: kürzeste offene Zeitbox (" + best.timeboxMinutes()
                + " min). Du kannst etwas anderes wählen oder nichts starten.");
    }

    private void startFocus() {
        Task selected = selectedTask();
        if (selected == null || (selected.status() != Status.READY && selected.status() != Status.ACTIVE)) return;
        if (activeTaskId != null && !activeTaskId.equals(selected.id())) pauseActiveTask();
        if (selected.status() == Status.READY) selected = replace(selected.start());
        activeTaskId = selected.id();
        elapsedSeconds = 0;
        pulse.start();
        timerLabel.setText("Fokuszeit läuft: 00:00  (Zeitbox " + selected.timeboxMinutes() + " min; ohne Ton oder Pop-up)");
        status.setText("Die Zeit wird nur angezeigt. Du kannst jederzeit pausieren oder aufhören.");
        save();
    }

    private void pauseFocus() {
        pulse.stop();
        pauseActiveTask();
        timerLabel.setText("Fokuszeit pausiert.");
        status.setText("Pause gespeichert. Die Aufgabe bleibt offen und kann später fortgesetzt werden.");
        save();
    }

    private void pauseActiveTask() {
        pulse.stop();
        Task active = find(activeTaskId);
        if (active != null && active.status() == Status.ACTIVE) replace(active.pause());
        activeTaskId = null;
        refresh();
    }

    private void tick() {
        elapsedSeconds++;
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        Task active = find(activeTaskId);
        if (active == null) {
            pulse.stop();
            return;
        }
        timerLabel.setText(String.format("Fokuszeit: %02d:%02d  (Zeitbox %d min)", minutes, seconds, active.timeboxMinutes()));
        if (elapsedSeconds == active.timeboxMinutes() * 60) {
            status.setText("Zeitbox erreicht. Weiter, abschließen oder pausieren - du entscheidest.");
        }
    }

    private void completeTask() {
        Task selected = selectedTask();
        if (selected == null || (selected.status() != Status.READY && selected.status() != Status.ACTIVE)) return;
        int actual;
        if (selected.id().equals(activeTaskId)) {
            actual = (elapsedSeconds + 59) / 60;
        } else {
            String input = JOptionPane.showInputDialog(frame, "Ungefähre tatsächlich benötigte Minuten:",
                    selected.timeboxMinutes());
            if (input == null) return;
            try {
                actual = Integer.parseInt(input.strip());
                if (actual < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                status.setText("Bitte eine nicht-negative Minutenzahl eingeben.");
                return;
            }
        }
        if (selected.id().equals(activeTaskId)) {
            pulse.stop();
            activeTaskId = null;
        }
        replace(selected.complete(actual));
        timerLabel.setText("Fokuszeit pausiert.");
        status.setText(actual <= selected.timeboxMinutes()
                ? "Erledigt. Der kleine Schritt ist abgeschlossen."
                : "Erledigt. Mehr Zeit als geplant ist kein Fehler - der Eintrag bleibt abgeschlossen.");
        save();
    }

    private void skipTask() {
        Task selected = selectedTask();
        if (selected == null || (selected.status() != Status.READY && selected.status() != Status.ACTIVE)) return;
        if (selected.id().equals(activeTaskId)) {
            pulse.stop();
            activeTaskId = null;
            timerLabel.setText("Fokuszeit pausiert.");
        }
        replace(selected.skipForNow());
        status.setText("Für jetzt übersprungen. Es gibt keine Strafe; eine Prognose bleibt unbewertet.");
        save();
    }

    private void bringBackTask() {
        Task selected = selectedTask();
        if (selected == null || selected.status() != Status.SKIPPED) return;
        replace(selected.bringBack());
        status.setText("Zur offenen Liste zurückgeholt.");
        save();
    }

    private void reviseForecast() {
        Task selected = selectedTask();
        if (selected == null || selected.status() == Status.DONE) return;
        JTextField probability = new JTextField(selected.probability().isPresent()
                ? Double.toString(selected.probability().getAsDouble() * 100.0) : "");
        JTextField basis = new JTextField();
        JPanel form = new JPanel(new GridLayout(0, 2, 7, 6));
        form.add(new JLabel("Neue Erfolgsprognose in %")); form.add(probability);
        form.add(new JLabel("Was ist neu / anders?")); form.add(basis);
        int answer = JOptionPane.showConfirmDialog(frame, form, "Prognose freiwillig aktualisieren",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        try {
            double p = Double.parseDouble(probability.getText().strip()) / 100.0;
            Task updated = selected.reviseForecast(p, basis.getText().strip(), Instant.now());
            replace(updated);
            status.setText("Prognose ergänzt. Frühere Schätzungen bleiben sichtbar; nichts wird automatisch angepasst.");
            save();
        } catch (IllegalArgumentException ex) {
            status.setText("Noch nicht geändert: " + ex.getMessage());
        }
    }

    private void removeTask() {
        int index = taskList.getSelectedIndex();
        if (index < 0) return;
        Task removed = listModel.remove(index);
        if (removed.id().equals(activeTaskId)) {
            pulse.stop();
            activeTaskId = null;
            timerLabel.setText("Fokuszeit pausiert.");
        }
        save();
        status.setText("Aus der lokalen Liste entfernt.");
    }

    private void refresh() {
        taskList.repaint();
        showDetails();
    }

    private void showDetails() {
        Task task = selectedTask();
        if (task == null) {
            details.setText("Füge eine kleine Aufgabe hinzu oder wähle einen Vorschlag.\n\nEs gibt kein Tageslimit und keine Streak.");
            return;
        }
        String forecast = task.probability().isPresent()
                ? String.format("%.0f%% (%d manuelle Prognose(n))", task.probability().getAsDouble() * 100.0, task.forecasts().size())
                : "keine Prognose eingetragen";
        String score = task.brierScore().isPresent()
                ? String.format("\nBrier-Score nach Abschluss: %.3f", task.brierScore().getAsDouble())
                : "";
        details.setText("Aufgabe: " + task.title() + "\n"
                + "Bereich: " + task.category().label() + "\n"
                + "Status: " + task.status().label() + "\n"
                + "Zeitbox: " + task.timeboxMinutes() + " min\n\n"
                + "Kontext: " + (task.context().isBlank() ? "(nicht angegeben)" : task.context()) + "\n\n"
                + "Fertig bedeutet: " + task.doneMeans() + "\n\n"
                + "Prognose: " + forecast + score);
        details.setCaretPosition(0);
    }

    private Task selectedTask() { return taskList.getSelectedValue(); }

    private Task find(String id) {
        if (id == null) return null;
        for (int i = 0; i < listModel.size(); i++) if (listModel.get(i).id().equals(id)) return listModel.get(i);
        return null;
    }

    private Task replace(Task updated) {
        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).id().equals(updated.id())) {
                listModel.set(i, updated);
                taskList.setSelectedIndex(i);
                return updated;
            }
        }
        return updated;
    }

    private void save() {
        try {
            List<Task> tasks = new ArrayList<>();
            for (int i = 0; i < listModel.size(); i++) tasks.add(listModel.get(i));
            GentleRoutineStore.save(GentleRoutineStore.defaultPath(), tasks);
        } catch (Exception ex) {
            status.setText("Die Änderung ist in der Ansicht, aber lokal nicht gespeichert: " + ex.getMessage());
        }
        refresh();
    }
}
