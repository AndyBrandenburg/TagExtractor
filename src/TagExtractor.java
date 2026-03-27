import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

import static java.nio.file.StandardOpenOption.CREATE;

public class TagExtractor extends JFrame {
    JTextArea frequencyTextArea = new JTextArea(30, 40);
    JScrollPane frequencyScroller = new JScrollPane(frequencyTextArea);

    public TagExtractor() {
        setTitle("Tag Extractor");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the frame on the screen

        //Title Panel//
        JPanel titlePnl = new JPanel();
        JLabel titleLbl = new JLabel("Tag Extractor");
        titleLbl.setHorizontalTextPosition(JLabel.CENTER);
        titleLbl.setVerticalTextPosition(JLabel.BOTTOM);
        titleLbl.setFont(titleLbl.getFont().deriveFont(24f));
        titlePnl.add(titleLbl);
        add(titlePnl, BorderLayout.NORTH);

        //Text Panel//
        JPanel textPnl = new JPanel();
        frequencyTextArea.setEditable(false);
        textPnl.add(frequencyScroller, BorderLayout.CENTER);
        add(textPnl, BorderLayout.CENTER);

        //Button Panel//
        JPanel buttonPnl = new JPanel();
        buttonPnl.setLayout(new GridLayout(1, 3));
        JButton fileBtn = new JButton("Select File");
        fileBtn.addActionListener(e -> wordFrequency());
        buttonPnl.add(fileBtn);
        add(buttonPnl, BorderLayout.SOUTH);

        JButton saveBtn = new JButton("Save Frequencies");
        saveBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File saveFile = chooser.getSelectedFile();
                try (BufferedWriter writer = Files.newBufferedWriter(saveFile.toPath(), CREATE)) {
                    writer.write(frequencyTextArea.getText());
                    JOptionPane.showMessageDialog(this, "Frequencies saved successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving frequencies: " + ex.getMessage());
                }
            }
        });
        buttonPnl.add(saveBtn);

        JButton quitBtn = new JButton("Quit");
        quitBtn.addActionListener(e -> System.exit(0));
        buttonPnl.add(quitBtn);

    }


    public void wordFrequency(){
        Map<String, Integer> wordMap = new HashMap<>();
        Set<String> stopWords = new TreeSet<>();
        StringTokenizer tokenizer;
        String rec = "";
        String workDir = "";
        String keyWord = "";
        JFileChooser chooser = new JFileChooser();
        File selectedFile;


        int line = 0;
        int currentFreq = 0;

        try {
            Path stopFile = Path.of(System.getProperty("user.dir"), "src", "English Stop Words.txt");
            BufferedReader stopReader = Files.newBufferedReader(stopFile);
            while ((rec = stopReader.readLine()) != null) {
                stopWords.add(rec.trim().toLowerCase());
            }
            stopReader.close();
            frequencyTextArea.append("Stop words file read! " + stopWords.size() + " stop words loaded.\n\n");

            if(chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
                frequencyTextArea.append("File not selected, try again.");

            }
            selectedFile = chooser.getSelectedFile();
            BufferedReader fileReader = new BufferedReader(new FileReader(selectedFile));

            while ((rec = fileReader.readLine()) != null) {
                line++;
                rec = rec.replaceAll("[^A-Za-z]+", " ");
                tokenizer = new StringTokenizer(rec);

                while (tokenizer.hasMoreTokens()) {
                    String token = tokenizer.nextToken().toLowerCase();
                    if (!stopWords.contains(token)) {
                        wordMap.put(token, wordMap.getOrDefault(token, 0) + 1);
                    }


                }
            }
            fileReader.close();

            List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(wordMap.entrySet());
            sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue()));


            frequencyTextArea.append("\nWord Frequencies:");
            for (Map.Entry<String, Integer> entry : sortedList) {
                frequencyTextArea.append("\n" + entry.getKey() + ": " + entry.getValue());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TagExtractor extractor = new TagExtractor();
            extractor.setVisible(true);
        });

    }
}
