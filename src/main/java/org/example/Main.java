
package org.example;

import java.io.*;
import java.time.LocalDate;
import java.util.Scanner;


public class Main {
    static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);

        double[] chuvas = new double[7];
        double[][] umidade = new double[4][4];
        int opcao = 0;
        double soma = 0;
        LocalDate data = LocalDate.now();


        System.out.println("\n--- Sistema Integrado do Agronegócio (AgroJava) ---");

        do {
            System.out.println("""
              
                 1 - Cadastrar Dados
                 2 - Exibir Mapa do Campo
                 3 - Relatório de Alertas de Irrigação
                 4 - Consultar Histórico
                 5 - Dashboard
                 6 - Gerar Relatório de Irrigação (Umidade.csv)
                 7 - Relatório da Fazenda
                 8 - Exportar Relatório da Fazenda para aqruivo.txt
                 9 - Sair
              
                 Escolha uma opção:""");
            opcao = entrada.nextInt();


            switch (opcao) {
                case 1:
                    for (int i = 0; i < chuvas.length; i++) {
                        System.out.println("\nRegistre o volume da chuva em mm (" + (i + 1) + "/7): ");
                        chuvas[i] = entrada.nextDouble();
                    }


                    for (int i = 0; i < umidade.length; i++) {
                        for (int j = 0; j < umidade[i].length; j++) {
                            System.out.println("\nInforme a umidade do Talhão [" + i + "][" + j + "] ( %): ");
                            umidade[i][j] = entrada.nextDouble();
                        }
                    }


                    registrarChuva(data, chuvas);
                    mapaUmidade(umidade);


                    break;


                case 2:
                    soma = 0;
                    int indchuva = 0;



                    for (int i = 0; i < chuvas.length; i++) {
                        soma += chuvas[i];
                        if (chuvas[i] > chuvas[indchuva]) {
                            indchuva = i;
                        }
                    }


                    System.out.println("\nMédia semanal de pluviosidade: " + (soma / 7) + " mm");
                    System.out.println("\nDia com maior índice de chuva: Dia " + (indchuva + 1));


                    System.out.println("\nUmidade dos talhões:");
                    for (int i = 0; i < umidade.length; i++) {
                        for (int j = 0; j < umidade[i].length; j++) {
                            System.out.print("[" + umidade[i][j] + "%] ");
                        }
                        System.out.println();
                    }
                    break;


                case 3:
                    System.out.println("\nAlertas de Irrigação dos Talhões:");
                    for (int i = 0; i < umidade.length; i++) {
                        for (int j = 0; j < umidade[i].length; j++) {
                            if (umidade[i][j] < 30.0) {
                                System.out.println("\nO Talhão [" + i + "][" + j + "] precisa de irrigação");
                            }
                        }
                    }
                    break;

                case 4:
                    historico();
                    break;


                case 5:
                    dashboard();
                    break;

                case 6:
                    relatorioUmidade();
                    break;

                case 7:
                    relatorioFazenda();
                    break;

                case 8:
                    exportarRelatorio(data);
                    break;

                case 9:
                    System.out.println("\nOperação encerrada...");
                    break;

                default:
                    System.out.println("\nOpção inválida!");
            }
        } while (opcao != 10);

        entrada.close();
    }


    public static void registrarChuva(LocalDate data, double[] chuvas) {
        double soma = 0;
        for (int i = 0; i < chuvas.length; i++) {
            soma += chuvas[i];
        }

        File arquivo = new File("arquivo.csv");
        boolean arquivoVazio = !arquivo.exists() || arquivo.length() == 0;


        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo, true))) {
            if (arquivoVazio) {
                escritor.write("=== Índice de Chuva por Dia ===");
                escritor.newLine();
                escritor.write("Data, Domingo, Segunda, Terça, Quarta, Quinta, Sexta, Sábado, Média, Total, Talhao, Umidade");
                escritor.newLine();
            }
            escritor.write(data + "," +
                    chuvas[0] + "," +
                    chuvas[1] + "," +
                    chuvas[2] + "," +
                    chuvas[3] + "," +
                    chuvas[4] + "," +
                    chuvas[5] + "," +
                    chuvas[6] + "," +
                    (soma / 7) + " mm," +
                    soma + " mm"
            );
            escritor.newLine();


            System.out.println("\nO Relatório foi Gerado com Sucesso!!");


        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    public static void historico(){
        try {
            BufferedReader leitor = new BufferedReader(new FileReader("arquivo.csv"));

            leitor.readLine();
            leitor.readLine();

            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(",");
                String data = dados[0];
                String media = dados[8];
                String total = dados[9];

                System.out.println("\nSemana: " + data);
                System.out.println("Média: " + media);
                System.out.println("Total: " + total);
                System.out.println("\n==================");
            }
            leitor.close();

            System.out.println("\nConsulta de Histórico realizada!!");

        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    public static void dashboard(){
        try {
            BufferedReader leitor = new BufferedReader(new FileReader("arquivo.csv"));



            leitor.readLine();
            leitor.readLine();



            String linha;
            double valor = 0.0;
            double maior = 0.0;
            double seca = 0.0;
            double volume = 0.0;
            int semanas = 0;

            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(",");
                valor = Double.parseDouble(dados[9].split(" ")[0]);

                if (semanas == 0) {
                    maior = valor;
                    seca = valor;
                } else {
                    if (valor >= maior) {
                        maior = valor;
                    }
                    if (valor <= seca) {
                        seca = valor;
                    }
                }

                volume += valor;
                semanas++;
            }

            leitor.close();

            System.out.println("========== DASHBOARD ==========");
            System.out.println("\nMédia Geral das semanas: " + (volume / semanas));
            System.out.println("Semana mais seca, menor chuva: " + seca + " mm");
            System.out.println("Semana mais chuvosa, maior chuva: " + maior + " mm");
            System.out.println("Volume total acumulado: " + volume + " mm");
            System.out.println("Quantidade de semanas registradas: " + semanas);



        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void mapaUmidade(double[][] umidade) {
        try {
            File arquivo = new File("umidade.csv");
            boolean escreverCabecalho = !arquivo.exists() || arquivo.length() == 0;

            BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo, true));
            String[] linhas = {"A", "B", "C", "D"};

            if (escreverCabecalho) {
                escritor.write("Talhao, Umidade, Status");
                escritor.newLine();
            }

            int i = 0;
            while (i < umidade.length) {
                int j = 0;
                while (j < umidade[i].length) {
                    String talhao = linhas[i] + (j + 1);
                    double valor = umidade[i][j];
                    String status;

                    if (valor < 20) {
                        status = "Critico";
                    } else if (valor <= 30) {
                        status = "Atencao";
                    } else {
                        status = "Adequado";
                    }

                    escritor.write(talhao + ", " + valor + ", " + status);
                    escritor.newLine();
                    j++;
                }
                i++;
            }

            escritor.close();
            System.out.println("\nMapa de umidade gerado com sucesso!!");
        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void relatorioUmidade() {
        try {
            BufferedReader leitor = new BufferedReader(new FileReader("umidade.csv"));
            String linha = leitor.readLine();

            int critico = 0;
            int atencao = 0;

            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(",");
                String talhao = dados[0];
                double valor = Double.parseDouble(dados[1]);

                if (valor < 20) {
                    critico++;
                    System.out.println(talhao + " | Umidade: " + valor + " | Status: Critico");
                } else if (valor <= 30) {
                    atencao++;
                    System.out.println(talhao + " | Umidade: " + valor + " | Status: Atencao");
                }
            }

            leitor.close();

            System.out.println("\n--- ALERTAS ---");
            System.out.println("Critico: " + critico);
            System.out.println("Atencao: " + atencao);
        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void relatorioFazenda() {
        try {
            BufferedReader leitor = new BufferedReader(new FileReader("umidade.csv"));
            String linha = leitor.readLine();

            double soma = 0;
            int total = 0;
            int criticos = 0;
            int adequados = 0;
            int irrigacao = 0;

            double menor = 0;
            String talhaoSeco = "";
            double maior = 0;
            String talhaoUmido = "";
            boolean primeiro = true;

            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(",");
                String talhao = dados[0];
                double valor = Double.parseDouble(dados[1]);

                soma = soma + valor;
                total++;

                if (valor < 20) {
                    criticos++;
                    irrigacao++;
                } else if (valor <= 30) {
                    irrigacao++;
                } else {
                    adequados++;
                }

                if (primeiro) {
                    menor = valor;
                    talhaoSeco = talhao;
                    maior = valor;
                    talhaoUmido = talhao;
                    primeiro = false;
                } else {
                    if (valor < menor) {
                        menor = valor;
                        talhaoSeco = talhao;
                    }
                    if (valor > maior) {
                        maior = valor;
                        talhaoUmido = talhao;
                    }
                }
            }

            leitor.close();

            System.out.println("===== RELATÓRIO DA FAZENDA =====");
            if (total > 0) {
                int media = (int) (soma / total);
                int percIrrigacao = (irrigacao * 100) / total;

                System.out.println("\nMedia Geral: " + media + "%");
                System.out.println("Talhoes Criticos: " + criticos);
                System.out.println("Talhoes Adequados: " + adequados);
                System.out.println("Necessidade de Irrigacao: " + percIrrigacao + "%");
                System.out.println("Talhao mais seco:");
                System.out.println(talhaoSeco + " - " + menor + "%");
                System.out.println("Talhao mais umido:");
                System.out.println(talhaoUmido + " - " + maior + "%");
            } else {
                System.out.println("Dados não cadastrados.");
            }
        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void exportarRelatorio(LocalDate data) {
        try {
            BufferedReader leitor = new BufferedReader(new FileReader("umidade.csv"));
            String linha = leitor.readLine();

            double soma = 0;
            int total = 0;
            int criticos = 0;
            int adequados = 0;
            int irrigacao = 0;

            double menor = 0;
            String talhaoSeco = "";
            double maior = 0;
            String talhaoUmido = "";
            boolean primeiro = true;

            while ((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(",");
                String talhao = dados[0];
                double valor = Double.parseDouble(dados[1]);

                soma = soma + valor;
                total++;

                if (valor < 20) {
                    criticos++;
                    irrigacao++;
                } else if (valor <= 30) {
                    irrigacao++;
                } else {
                    adequados++;
                }

                if (primeiro) {
                    menor = valor;
                    talhaoSeco = talhao;
                    maior = valor;
                    talhaoUmido = talhao;
                    primeiro = false;
                } else {
                    if (valor < menor) {
                        menor = valor;
                        talhaoSeco = talhao;
                    }
                    if (valor > maior) {
                        maior = valor;
                        talhaoUmido = talhao;
                    }
                }
            }

            leitor.close();

            BufferedWriter escritor = new BufferedWriter(new FileWriter("relatorio_fazenda.txt"));

            escritor.write("===== RELATORIO DA FAZENDA =====");
            escritor.newLine();
            escritor.write("Data: " + data);
            escritor.newLine();

            if (total > 0) {
                int media = (int) (soma / total);
                int percIrrigacao = (irrigacao * 100) / total;

                escritor.write("Media Geral: " + media + "%");
                escritor.newLine();
                escritor.write("Talhoes Criticos: " + criticos);
                escritor.newLine();
                escritor.write("Talhoes Adequados: " + adequados);
                escritor.newLine();
                escritor.write("Necessidade de Irrigacao: " + percIrrigacao + "%");
                escritor.newLine();
                escritor.write("Talhao mais seco:");
                escritor.newLine();
                escritor.write(talhaoSeco + " - " + menor + "%");
                escritor.newLine();
                escritor.write("Talhao mais umido:");
                escritor.newLine();
                escritor.write(talhaoUmido + " - " + maior + "%");
                escritor.newLine();
            } else {
                escritor.write("Dados não cadastrados.");
                escritor.newLine();
            }

            escritor.close();
            System.out.println("\nRelatório exportado para relatorio_fazenda.txt!");
        } catch (IOException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}



 