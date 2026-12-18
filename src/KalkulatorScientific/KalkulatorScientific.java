package KalkulatorScientific;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

public class KalkulatorScientific extends JFrame implements ActionListener {
    private JTextField textField = new JTextField();
    private Font myFont = new Font("Arial", Font.BOLD, 20);

    private String[] utama = {
        "2nd", "π", "e", "±",
        "x²", "1/x", "|x|", "mod",
        "√x", "(", ")", "n!",
        "xʸ", "10ˣ", "log", "ln",
        "sin", "cos", "tan", "exp"
    };
    private String[] kedua = {
        "1st", "π", "e", "±",
        "x³", "1/x", "|x|", "mod",
        "³√x", "(", ")", "n!",
        "ʸ√x", "2ˣ", "logᵧ", "eˣ",
        "asin", "acos", "atan", "exp"
    };
    private JButton[] scientificButtons = new JButton[utama.length];
    private JButton sudutButton;
    private JToggleButton feButton = new JToggleButton("F-E");
    private JButton fungsiButton;
    private JPopupMenu menu = new JPopupMenu();
    private double memori = 0;
    private boolean hasilBaru = false;

    private double[] angka = new double[100];
    private String[] tanda = new String[100];
    private int jumlah = 0;
    private int kurung = 0;
    private double result = 0;
    private boolean selesai = false;

    public KalkulatorScientific() {
        setTitle("Kalkulator Scientific");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setPreferredSize(new Dimension(720, 555));
        setLayout(null);

        textField.setBounds(50, 25, 620, 50);
        textField.setFont(myFont);
        textField.setEditable(false);
        add(textField);

        String[] dasar = {
            "1", "2", "3", "+",
            "4", "5", "6", "-",
            "7", "8", "9", "*",
            ".", "0", "=", "/"
        };
        JPanel panel = new JPanel(new GridLayout(4, 4, 10, 10));
        panel.setBounds(370, 155, 300, 300);
        for (int i = 0; i < dasar.length; i++) {
            panel.add(buatTombol(dasar[i]));
        }
        add(panel);

        JButton delButton = buatTombol("Del");
        JButton clrButton = buatTombol("C");
        delButton.setBounds(370, 475, 145, 50);
        clrButton.setBounds(525, 475, 145, 50);
        add(delButton);
        add(clrButton);

        JPanel scientific = new JPanel(new GridLayout(4, 4, 10, 10));
        scientific.setBounds(50, 155, 300, 300);
        JPanel trigonometri = new JPanel(new GridLayout(1, 4, 10, 10));
        trigonometri.setBounds(50, 475, 300, 50);
        for (int i = 0; i < scientificButtons.length; i++) {
            scientificButtons[i] = buatTombol(utama[i]);
            if (i < 16) {
                scientific.add(scientificButtons[i]);
            } else {
                trigonometri.add(scientificButtons[i]);
            }
        }
        add(scientific);
        add(trigonometri);

        JPanel mode = new JPanel(new GridLayout(1, 3, 10, 10));
        mode.setBounds(50, 95, 300, 40);
        sudutButton = buatTombol("DEG");
        fungsiButton = buatTombol("f(x) ▼");
        feButton.setFont(myFont);
        feButton.addActionListener(this);
        feButton.setFocusable(false);
        mode.add(sudutButton);
        mode.add(feButton);
        mode.add(fungsiButton);
        add(mode);

        String[] fungsi = {"floor", "ceil", "round", "rand"};
        for (int i = 0; i < fungsi.length; i++) {
            JMenuItem item = new JMenuItem(fungsi[i]);
            item.setFont(myFont);
            item.addActionListener(this);
            menu.add(item);
        }

        JPanel memory = new JPanel(new GridLayout(1, 5, 10, 10));
        memory.setBounds(370, 95, 300, 40);
        String[] nama = {"MC", "MR", "M+", "M-", "MS"};
        for (int i = 0; i < nama.length; i++) {
            memory.add(buatTombol(nama[i]));
        }
        add(memory);

        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton buatTombol(String nama) {
        JButton tombol = new JButton(nama);
        tombol.setFont(myFont);
        tombol.addActionListener(this);
        tombol.setFocusable(false);
        tombol.setMargin(new Insets(2, 2, 2, 2));
        return tombol;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String tombol = e.getActionCommand();
        String text = textField.getText();

        for (int i = 0; i < 10; i++) {
            if (tombol.equals(String.valueOf(i))) {
                if (hasilBaru) text = "";
                if (text.length() < 16) textField.setText(text + i);
                hasilBaru = false;
                return;
            }
        }
        if (tombol.equals(".")) {
            if (hasilBaru) text = "";
            if (text.isEmpty() || text.equals("-")) text += "0";
            if (!text.contains(".")) textField.setText(text + ".");
            hasilBaru = false;
            return;
        }
        if (tombol.equals("C")) {
            bersihkan();
            return;
        }
        if (tombol.equals("Del")) {
            if (text.contains("E")) text = "";
            if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
            textField.setText(text);
            hasilBaru = false;
            return;
        }

        if (tombol.equals("2nd") || tombol.equals("1st")) {
            for (int i = 0; i < scientificButtons.length; i++) {
                if (tombol.equals("2nd")) scientificButtons[i].setText(kedua[i]);
                else scientificButtons[i].setText(utama[i]);
            }
            return;
        }
        if (e.getSource() == sudutButton) {
            if (tombol.equals("DEG")) sudutButton.setText("RAD");
            else if (tombol.equals("RAD")) sudutButton.setText("GRAD");
            else sudutButton.setText("DEG");
            return;
        }
        if (e.getSource() == fungsiButton) {
            menu.show(fungsiButton, 0, fungsiButton.getHeight());
            return;
        }

        if (selesai && hasilBaru && tombol.equals("(")) text = "";
        selesai = false;
        if (tombol.equals("MC")) {
            memori = 0;
            return;
        }
        if (tombol.equals("MR") || tombol.equals("π") || tombol.equals("e") || tombol.equals("rand")) {
            double nilai = memori;
            if (tombol.equals("π")) nilai = Math.PI;
            if (tombol.equals("e")) nilai = Math.E;
            if (tombol.equals("rand")) nilai = Math.random();
            if (text.equals("-")) nilai = -nilai;
            tampilkan(nilai);
            return;
        }

        // Perkalian implisit sebelum kurung buka.
        if (tombol.equals("(")) {
            if (text.equals("-")) text = "-1";
            if (!text.isEmpty() && !text.equals("Error")) {
                prosesOperator("*", nilaiLayar(text));
                if (textField.getText().equals("Error")) return;
            }
            simpan("(", 0);
            return;
        }
        if (text.isEmpty() || text.equals("-") || text.equals("Error")) {
            if (tombol.equals("±") || tombol.equals("-")) {
                if (text.equals("-")) textField.setText("");
                else textField.setText("-");
                hasilBaru = false;
            }
            return;
        }

        double x = nilaiLayar(text);

        if (tombol.equals("MS")) memori = x;
        else if (tombol.equals("M+")) memori += x;
        else if (tombol.equals("M-")) memori -= x;
        else if (tombol.equals("F-E")) tampilkan(x);
        else if (tombol.equals("±")) {
            if (hasilBaru) tampilkan(-x);
            else if (text.startsWith("-")) textField.setText(text.substring(1));
            else textField.setText("-" + text);
        } else if (prioritas(tombol) > 0 || tombol.equals("=") || tombol.equals(")")) {
            prosesOperator(tombol, x);
        } else {
            scientific(tombol, x);
        }
    }

    private void scientific(String tombol, double x) {
        if (tombol.equals("x²")) tampilkan(x * x);
        if (tombol.equals("x³")) tampilkan(x * x * x);
        if (tombol.equals("√x")) tampilkan(Math.sqrt(x));
        if (tombol.equals("³√x")) tampilkan(Math.cbrt(x));
        if (tombol.equals("1/x")) tampilkan(1 / x);
        if (tombol.equals("|x|")) tampilkan(Math.abs(x));
        if (tombol.equals("10ˣ")) tampilkan(Math.pow(10, x));
        if (tombol.equals("2ˣ")) tampilkan(Math.pow(2, x));
        if (tombol.equals("eˣ")) tampilkan(Math.exp(x));
        if (tombol.equals("log")) tampilkan(Math.log10(x));
        if (tombol.equals("ln")) tampilkan(Math.log(x));
        if (tombol.equals("floor")) tampilkan(Math.floor(x));
        if (tombol.equals("ceil")) tampilkan(Math.ceil(x));
        if (tombol.equals("round")) tampilkan(Math.floor(x + 0.5));
        if (tombol.equals("n!")) {
            // 171! melebihi nilai maksimum double.
            if (x < 0 || x > 170 || x % 1 != 0) {
                error();
                return;
            }
            double faktorial = 1;
            for (int i = 2; i <= x; i++) {
                faktorial = faktorial * i;
            }
            tampilkan(faktorial);
        }

        double satuan = 1;
        if (sudutButton.getText().equals("DEG")) satuan = Math.PI / 180;
        if (sudutButton.getText().equals("GRAD")) satuan = Math.PI / 200;
        double rad = x * satuan;
        if (tombol.equals("sin")) {
            if (rad % Math.PI == 0) tampilkan(0);
            else tampilkan(Math.sin(rad));
        }
        if (tombol.equals("cos")) {
            if (Math.abs(rad % Math.PI) == Math.PI / 2) tampilkan(0);
            else tampilkan(Math.cos(rad));
        }
        if (tombol.equals("tan")) {
            if (Math.abs(rad % Math.PI) == Math.PI / 2) error();
            else if (rad % Math.PI == 0) tampilkan(0);
            else tampilkan(Math.tan(rad));
        }
        if (tombol.equals("asin")) tampilkan(Math.asin(x) / satuan);
        if (tombol.equals("acos")) tampilkan(Math.acos(x) / satuan);
        if (tombol.equals("atan")) tampilkan(Math.atan(x) / satuan);
    }

    private double hitung(double num1, double num2, String operator) {
        switch (operator) {
            case "+": return num1 + num2;
            case "-": return num1 - num2;
            case "*": return num1 * num2;
            case "/": return num1 / num2;
            case "mod": return num1 % num2;
            case "xʸ": return Math.pow(num1, num2);
            case "exp": return num1 * Math.pow(10, num2);
            case "logᵧ":
                if (num2 <= 0 || num2 == 1) return Double.NaN;
                return Math.log(num1) / Math.log(num2);
            case "ʸ√x":
                if (num2 == 0) return Double.NaN;
                if (num1 < 0 && Math.abs(num2 % 2) == 1) {
                    return -Math.pow(-num1, 1 / num2);
                }
                return Math.pow(num1, 1 / num2);
        }
        return Double.NaN;
    }

    private int prioritas(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("/") || op.equals("mod")) return 2;
        if (op.equals("xʸ") || op.equals("ʸ√x") || op.equals("logᵧ")) return 3;
        if (op.equals("exp")) return 4;
        return 0;
    }

    private void simpan(String operator, double nilai) {
        if (jumlah == angka.length) {
            error();
            return;
        }
        angka[jumlah] = nilai;
        tanda[jumlah] = operator;
        jumlah++;
        if (operator.equals("(")) kurung++;
        textField.setText("");
        hasilBaru = false;
    }

    private void prosesOperator(String tombol, double nilai) {
        if (tombol.equals(")") && kurung == 0) return;

        // Operator dengan prioritas sama dievaluasi dari kiri ke kanan.
        while (jumlah > 0) {
            String operator = tanda[jumlah - 1];
            if (prioritas(operator) < prioritas(tombol)) break;

            jumlah--;
            if (operator.equals("(")) {
                kurung--;
                if (tombol.equals(")")) break;
            } else {
                nilai = hitung(angka[jumlah], nilai, operator);
                if (!Double.isFinite(nilai)) {
                    error();
                    return;
                }
            }
        }

        if (tombol.equals("=") || tombol.equals(")")) {
            tampilkan(nilai);
            selesai = tombol.equals("=");
        } else {
            simpan(tombol, nilai);
        }
    }

    private double nilaiLayar(String text) {
        // Perhitungan lanjutan memakai hasil sebelum pembulatan.
        if (hasilBaru) return result;
        return Double.parseDouble(text);
    }

    private void tampilkan(double nilai) {
        if (!Double.isFinite(nilai)) {
            error();
            return;
        }
        if (nilai == 0) nilai = Math.abs(nilai);
        result = nilai;
        hasilBaru = true;
        String pola = "0.##############";
        if (feButton.isSelected() || Math.abs(nilai) >= 1e15
                || (nilai != 0 && Math.abs(nilai) < 1e-6)) {
            pola += "E0";
        }
        DecimalFormat format = new DecimalFormat(pola);
        textField.setText(format.format(nilai).replace(',', '.'));
    }

    private void bersihkan() {
        textField.setText("");
        jumlah = 0;
        kurung = 0;
        result = 0;
        hasilBaru = false;
        selesai = false;
    }

    private void error() {
        bersihkan();
        textField.setText("Error");
        hasilBaru = true;
    }

    public static void main(String[] args) {
        new KalkulatorScientific();
    }
}
