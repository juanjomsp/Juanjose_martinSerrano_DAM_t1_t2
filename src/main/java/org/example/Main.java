package org.example;

import entidades.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Liga.class)
                .addAnnotatedClass(Equipo.class)
                .addAnnotatedClass(Jugador.class)
                .addAnnotatedClass(Entrenador.class)
                .buildSessionFactory();

        try {
            // BLOQUE 1: CREACIÓN INICIAL
            Session session = factory.getCurrentSession();
            session.beginTransaction();

            Liga liga = new Liga("La Liga", LocalDate.of(2025, 8, 15), LocalDate.of(2026, 5, 20));
            Equipo madrid = new Equipo("Real Madrid", "Madrid", liga);
            Equipo barca = new Equipo("FC Barcelona", "Barcelona", liga);
            Equipo atleti = new Equipo("Atletico Madrid", "Madrid", liga);

            session.persist(liga);
            session.persist(madrid);
            session.persist(barca);
            session.persist(atleti);

            // Guardamos IDs para recuperarlos luego
            session.persist(new Jugador("Mbappe", "Delantero", 180.0, 15, "Francia", madrid));
            session.persist(new Jugador("Vinicius", "Delantero", 150.0, 12, "Brasil", madrid));
            Jugador lamine = new Jugador("Lamine Yamal", "Extremo", 120.0, 5, "España", barca);
            Jugador gavi = new Jugador("Gavi", "MC", 90.0, 2, "España", barca);
            session.persist(lamine);
            session.persist(gavi);
            session.persist(new Jugador("Griezmann", "Delantero", 80.0, 10, "Francia", atleti));
            session.persist(new Jugador("Oblak", "Portero", 40.0, 0, "Eslovenia", atleti));

            session.persist(new Entrenador("Ancelotti", "A", 25, madrid));
            session.persist(new Entrenador("Hansi Flick", "A", 10, barca));
            session.persist(new Entrenador("Cholo Simeone", "A", 8, atleti));

            session.getTransaction().commit();

            // BLOQUE 2: COMPARATIVA ANTES Y DESPUÉS
            session = factory.getCurrentSession();
            session.beginTransaction();

            System.out.println("\n=== SITUACIÓN INICIAL (ANTES DE FICHAJES) ===");
            List<Equipo> todos = session.createQuery("from Equipo", Equipo.class).getResultList();
            for (Equipo eq : todos) {
                System.out.println("Equipo: " + eq.getNombreEquipo());
                // Forzamos la carga de jugadores para evitar el NullPointer
                if (eq.getJugadores() != null) {
                    eq.getJugadores().forEach(j -> System.out.println("  - " + j.getNombre()));
                }
            }

            System.out.println("\n>>> EJECUTANDO FICHAJES (Lamine y Gavi al Madrid)...");
            // Buscamos a los jugadores por sus IDs generados
            Jugador f1 = session.get(Jugador.class, lamine.getId());
            Jugador f2 = session.get(Jugador.class, gavi.getId());
            Equipo destino = session.get(Equipo.class, madrid.getId());

            if (f1 != null && f2 != null && destino != null) {
                f1.setEquipo(destino);
                f2.setEquipo(destino);
                session.merge(f1);
                session.merge(f2);
            }

            // Sincronizamos cambios
            session.flush();
            session.clear();

            System.out.println("\n=== SITUACIÓN FINAL (TRAS FICHAJES) ===");
            Equipo realMadridFinal = session.get(Equipo.class, madrid.getId());
            System.out.println("Nuevos jugadores del " + realMadridFinal.getNombreEquipo() + ":");
            realMadridFinal.getJugadores().forEach(j -> System.out.println("  > " + j.getNombre()));

            session.getTransaction().commit();

        } catch (Exception e) {
            System.err.println("Error en la ejecución: " + e.getMessage());
            e.printStackTrace();
        } finally {
            factory.close();
        }
    }
}