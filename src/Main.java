import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) {

        //Generar lista de 20 numeros enteros (1 al 20)
        List<Integer> numeros = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            numeros.add(i);
        }

        //Creacion pool de hilos fijo de tamaño 4
        ExecutorService pool = Executors.newFixedThreadPool(4);

        //Lista para almacenar los Future con los resultados
        List<Future<Integer>> resultadosFuturos = new ArrayList<>();

        //Enviar tareas al pool para calcular cuadrados
        for (Integer numero : numeros) {
            //Crear tarea Callable que devuelve un resultado
            Callable<Integer> tarea = () -> {
                int cuadrado = numero * numero;

                //Imprimir informacion de la ejecucion
                System.out.printf("Numero: %2d | Cuadrado: %3d | Hilo: %s%n",
                        numero, cuadrado, Thread.currentThread().getName());

                //pausa para simular procesamiento
                Thread.sleep(100);

                return cuadrado;
            };

            //Enviar tare al pool y guardar el Future
            Future<Integer> futuro = pool.submit(tarea);
            resultadosFuturos.add(futuro);
        }

        //Recolectar resultados con Future.get()
        List<Integer> resultados = new ArrayList<>();
        for (Future<Integer> futuro : resultadosFuturos) {
            try {
                resultados.add(futuro.get());  // Bloquea hasta que el resultado este disponible
            } catch (InterruptedException | ExecutionException e) {
                System.out.println("Error obteniendo resultado: " + e.getMessage());
            }
        }

        //Cerrar el pool correctamente
        pool.shutdown();

        //Esperar a que todas las tareas terminen
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
        }

        //Mostrar todos los resultados en orden
        System.out.println("= RESULTADOS EN ORDEN =");
        for (int i = 0; i < resultados.size(); i++) {
            System.out.printf("Numero %2d → Cuadrado: %3d%n",
                    numeros.get(i), resultados.get(i));
        }

        System.out.println("Proceso completado. Pool cerrado.");
    }
}