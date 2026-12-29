package matrixgame.learning.math;

import matrixgame.learning.quest.HighScoreStore;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.prefs.Preferences;

/** Interactive Swing training panel with adaptive practice and local-only high scores. */
public final class MathTrainingPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String AUTO = "Automatisch: sinnvoller nächster Schwerpunkt";
    private static final String GAME_ID = "matrixgame-adaptive-math-v0.1";

    private final MathTrainingEngine.AdaptiveProgress progress = new MathTrainingEngine.AdaptiveProgress();
    private final Preferences preferences = Preferences.userNodeForPackage(MathTrainingPanel.class);
    private final JComboBox<String> skillChoice = new JComboBox<>();
    private final JLabel summary = new JLabel();
    private final JLabel best = new JLabel();
    private final JLabel taskTitle = new JLabel("Bereit für die nächste Aufgabe");
    private final JTextArea prompt = new JTextArea(3, 58);
    private final JTextArea feedback = new JTextArea(6, 58);
    private final JTextField answer = new JTextField(22);
    private final JButton checkButton = new JButton("Antwort prüfen");
    private final JButton nextButton = new JButton("Neue Aufgabe");
    private final JButton hintButton = new JButton("Hinweis");
    private final JButton saveButton = new JButton("Runde lokal speichern");

    private long sessionSeed = System.nanoTime();
    private long taskCounter;
    private long startedNanos = System.nanoTime();
    private MathTrainingEngine.Task currentTask;
    private boolean answered;

    public MathTrainingPanel() {
        super(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        buildInterface();
        showNextTask();
        updateSummary();
    }

    private void buildInterface() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("MATHE-WERKSTATT");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        JLabel subtitle = new JLabel("Rechnen · verstehen · anwenden · den nächsten passenden Schwierigkeitsgrad finden");
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(12));
        summary.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        best.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        header.add(summary);
        header.add(Box.createVerticalStrut(4));
        header.add(best);
        add(header, BorderLayout.NORTH);

        for (MathTrainingEngine.Skill skill : MathTrainingEngine.Skill.values()) skillChoice.addItem(skill.label());
        skillChoice.insertItemAt(AUTO, 0);
        skillChoice.setSelectedIndex(0);

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        selector.add(new JLabel("Trainingsbereich:"));
        selector.add(skillChoice);
        selector.add(nextButton);
        selector.add(hintButton);

        JPanel question = new JPanel(new GridBagLayout());
        question.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Deine Aufgabe"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(3, 4, 8, 4);
        taskTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        question.add(taskTitle, c);

        c.gridy++;
        prompt.setEditable(false);
        prompt.setLineWrap(true);
        prompt.setWrapStyleWord(true);
        prompt.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        prompt.setOpaque(false);
        prompt.setFocusable(false);
        question.add(prompt, c);

        c.gridy++;
        c.gridwidth = 1;
        c.weightx = 0;
        question.add(new JLabel("Deine Antwort:"), c);
        c.gridx = 1;
        c.weightx = 1;
        question.add(answer, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.weightx = 1;
        c.insets = new Insets(8, 4, 3, 4);
        question.add(checkButton, c);

        feedback.setEditable(false);
        feedback.setLineWrap(true);
        feedback.setWrapStyleWord(true);
        feedback.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        feedback.setText("Löse die Aufgabe in deinem Tempo. Du kannst einen Hinweis abrufen.");
        JScrollPane feedbackScroll = new JScrollPane(feedback);
        feedbackScroll.setBorder(BorderFactory.createTitledBorder("Rückmeldung und Lösungsweg"));
        feedbackScroll.setPreferredSize(new Dimension(690, 170));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(selector, BorderLayout.NORTH);
        center.add(question, BorderLayout.CENTER);
        center.add(feedbackScroll, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        footer.add(saveButton);
        JLabel rules = new JLabel("Richtig: +2 XP · Fehler: kein Punktverlust · kein Timer · Bestwerte bleiben lokal.");
        rules.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
        footer.add(rules);
        add(footer, BorderLayout.SOUTH);

        nextButton.addActionListener(event -> showNextTask());
        checkButton.addActionListener(event -> checkAnswer());
        answer.addActionListener(event -> checkAnswer());
        hintButton.addActionListener(event -> showHint());
        saveButton.addActionListener(event -> saveLocally());
    }

    private MathTrainingEngine.Skill selectedSkill() {
        int index = skillChoice.getSelectedIndex();
        if (index <= 0) return progress.recommendedSkill();
        return MathTrainingEngine.Skill.values()[index - 1];
    }

    private void showNextTask() {
        MathTrainingEngine.Skill skill = selectedSkill();
        int difficulty = progress.difficulty(skill);
        currentTask = MathTrainingEngine.createTask(skill, sessionSeed + taskCounter++, difficulty);
        answered = false;
        taskTitle.setText(skill.label() + " · Stufe " + difficulty);
        prompt.setText(currentTask.prompt());
        answer.setText("");
        answer.setEditable(true);
        checkButton.setEnabled(true);
        answer.requestFocusInWindow();
        feedback.setText("Arbeite in deinem Tempo. Bei Bedarf zeigt dir „Hinweis“ den ersten Lösungsschritt.");
        updateSummary();
    }

    private void checkAnswer() {
        if (currentTask == null || answered) return;
        MathTrainingEngine.Grade result = MathTrainingEngine.grade(currentTask, answer.getText());
        progress.record(currentTask.skill(), result.correct());
        answered = true;
        answer.setEditable(false);
        checkButton.setEnabled(false);
        if (result.correct()) {
            feedback.setText("Richtig! +2 XP.\n\n" + result.explanation()
                    + "\n\nGute Arbeit. Du kannst direkt mit einer neuen Aufgabe weitermachen.");
        } else {
            feedback.setText("Noch nicht — deine bisher verdienten XP bleiben erhalten.\n"
                    + "Erwartet: " + result.expectedAnswer() + "\n\n"
                    + result.explanation()
                    + "\n\nDer nächste Versuch kann eine ähnliche Aufgabe enthalten; ein Fehler ist ein Lernhinweis, kein Abzug.");
        }
        updateSummary();
    }

    private void showHint() {
        if (currentTask == null) return;
        feedback.setText("Hinweis:\n" + currentTask.hint());
    }

    private void saveLocally() {
        if (progress.totalAttempts() == 0) {
            feedback.setText("Noch keine bearbeitete Aufgabe vorhanden. Eine lokale Speicherung ist nach dem Start einer Runde möglich.");
            return;
        }
        Path file = Path.of(System.getProperty("user.home"), ".matrixgame", "math-training-highscores.jsonl");
        long elapsedMillis = (System.nanoTime() - startedNanos) / 1_000_000L;
        try {
            HighScoreStore.append(file, "local", GAME_ID, progress.xp(), elapsedMillis);
            int previousBest = preferences.getInt("bestXp", 0);
            int bestXp = Math.max(previousBest, progress.xp());
            preferences.putInt("bestXp", bestXp);
            best.setText("Lokaler Bestwert: " + bestXp + " XP · Verlauf: " + file);
            feedback.setText("Gespeichert — ausschließlich auf diesem Gerät.\n" + file
                    + "\nEs wurde nichts an GitHub oder einen Server übertragen.");
        } catch (IOException ex) {
            feedback.setText("Lokales Speichern fehlgeschlagen: " + ex.getMessage());
        }
    }

    private void updateSummary() {
        double accuracy = 100.0 * progress.accuracy();
        summary.setText(String.format(Locale.GERMAN,
                "Aufgaben: %d · richtig: %d · Genauigkeit: %.1f %% · XP: %d",
                progress.totalAttempts(), progress.totalCorrect(), accuracy, progress.xp()));
        int bestXp = preferences.getInt("bestXp", 0);
        best.setText("Lokaler Bestwert: " + bestXp + " XP · Empfehlung: " + progress.recommendedSkill().label());
        saveButton.setEnabled(progress.totalAttempts() > 0);
    }
}
