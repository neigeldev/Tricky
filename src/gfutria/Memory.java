package gfutria;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * clase para que el juego aprenda
 * guarda las jugadas malas para no repetirlas
 * @author John
 * @version 1.0
 */
public class Memory
{
    private int row, col;
    private Neurons neuron;
    private String loser; // la jugada que hizo cuando perdio

    // constructor
    public Memory()
    {
        row = 0;
        col = 0;
        loser = "";
        read(); // cargo lo que tenia guardado
    }

    // este metodo decide donde jugar mirando la memoria
    public boolean remember(int triky[][])
    {
        JOptionPane.showMessageDialog(null, "Knowledge...", "Memory", JOptionPane.INFORMATION_MESSAGE);

        // guardo las casillas vacias
        ArrayList<int[]> vacias = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (triky[i][j] == 0) {
                    vacias.add(new int[]{i, j});
                }
            }
        }

        if (vacias.isEmpty()) return false;

        // busco una casilla que no este en la memoria de jugadas malas
        for (int[] pos : vacias)
        {
            String clave = getClave(triky, pos[0], pos[1]);
            if (!neuron.verify(clave) && !rotation(clave))
            {
                row = pos[0];
                col = pos[1];
                loser = clave;
                return true;
            }
        }

        // si todas estan en memoria no sabe que hacer
        loser = "";
        return false;
    }

    // arma la clave del tablero como string tipo "012:100:020"
    private String getClave(int[][] triky, int r, int c)
    {
        String clave = "";
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == r && j == c)
                    clave += "1"; // aqui jugaria la IA
                else
                    clave += triky[i][j];
            }
            if (i < 2) clave += ":";
        }
        return clave;
    }

    // verifica si la clave o alguna rotacion esta en memoria
    private boolean rotation(String key)
    {
        String keyR = key;
        for (int i = 0; i < 3; i++) {
            keyR = rotar(keyR);
            if (neuron.verify(keyR)) return true;
        }
        return false;
    }

    // rota el tablero 90 grados
    private String rotar(String key)
    {
        char[][] board = new char[3][3];
        int idx = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = key.charAt(idx++);
                if (j < 2 && key.charAt(idx) == ':') idx++;
            }
            if (i < 2) idx++;
        }

        char[][] nueva = new char[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                nueva[j][2 - i] = board[i][j];
            }
        }

        String resultado = "";
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                resultado += nueva[i][j];
            }
            if (i < 2) resultado += ":";
        }
        return resultado;
    }

    public int getRow() { return row; }

    public int getCol() { return col; }

    // cuando termina el juego guarda si perdio
    public void gameOver()
    {
        if (!loser.isEmpty()) {
            if (!neuron.verify(loser)) {
                neuron.save(loser); // aprende de la derrota
            }
            loser = "";
        }
        save();
    }

    // borra todo lo que aprendio
    public void clear()
    {
        neuron = new Neurons();
        save();
        JOptionPane.showMessageDialog(null, "This requirement was not implemented.", "Memory", JOptionPane.INFORMATION_MESSAGE);
    }

    // retorna la lista de lo que aprendio
    public ArrayList <String> brain()
    {
        return neuron.getNeurons();
    }

    // guarda en el archivo
    private void save()
    {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("data/triky.dat"));
            oos.writeObject(neuron);
            oos.close();
        } catch (IOException e) {
            System.out.println("Error saving file!");
        }
    }

    // lee el archivo guardado
    private void read()
    {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("data/triky.dat"));
            neuron = (Neurons) ois.readObject();
            ois.close();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading file, or no file exists. An empty file will be created!");
            neuron = new Neurons();
        }
    }
}
