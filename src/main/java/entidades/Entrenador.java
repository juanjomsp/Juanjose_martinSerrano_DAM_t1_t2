package entidades;

import jakarta.persistence.*;

@Entity
@Table(name = "Entrenador")
public class Entrenador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "calificacion")
    private String calificacion;

    @Column(name = "titulos")
    private int titulos;

    @OneToOne
    @JoinColumn(name = "id_equipo")
    private Equipo equipo;

    public Entrenador() {}

    public Entrenador(String nombre, String calificacion, int titulos, Equipo equipo) {
        this.nombre = nombre;
        this.calificacion = calificacion;
        this.titulos = titulos;
        this.equipo = equipo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCalificacion() { return calificacion; }
    public void setCalificacion(String calificacion) { this.calificacion = calificacion; }

    public int getTitulos() { return titulos; }
    public void setTitulos(int titulos) { this.titulos = titulos; }

    public Equipo getEquipo() { return equipo; }
    public void setEquipo(Equipo equipo) { this.equipo = equipo; }
}