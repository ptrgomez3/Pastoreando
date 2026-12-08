package com.ismael.plataformas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Calendario de actividades 2027 (tomado del PDF CALENDARIO_2027). */
public class Events {
    public static class Ev {
        public final LocalDate start, end;
        public final String title;
        Ev(LocalDate s, LocalDate e, String t) { start = s; end = e; title = t; }
    }

    public static final List<Ev> ALL = new ArrayList<>();

    private static void a(int m, int d, String t) {
        ALL.add(new Ev(LocalDate.of(2027, m, d), LocalDate.of(2027, m, d), t));
    }
    private static void r(int m1, int d1, int m2, int d2, String t) {
        ALL.add(new Ev(LocalDate.of(2027, m1, d1), LocalDate.of(2027, m2, d2), t));
    }

    static {
        // ENERO
        a(1, 2, "Día de ayuno y oración");
        r(1, 6, 1, 16, "10 días de oración");
        a(1, 12, "Junta de pastores (evaluación de cada iglesia)");
        r(1, 15, 1, 17, "Comm Bootcamp");
        a(1, 16, "Iniciación MIyA, Dorcas y MM");
        r(1, 18, 1, 23, "Gira de motivación Una Voz 27");
        r(1, 23, 1, 30, "Semana de mayordomía");
        a(1, 24, "Juntas de colportores y Dir. pub. (iglesia local - Misión)");
        a(1, 26, "Capacitación de Diáconos y Diaconisas");
        r(1, 29, 1, 31, "Taller de organismos JA");
        a(1, 30, "Capacitación de Dorcas");
        a(1, 31, "Lanzamiento de eventos GM");
        // FEBRERO
        a(2, 3, "Auditoría Unidad Morelos");
        a(2, 4, "Junta de pastores");
        a(2, 6, "Congreso de mayordomía");
        a(2, 7, "Capacitación Creadores de contenido");
        a(2, 10, "Taller de EBV virtual");
        a(2, 10, "Ministerio Infantil y Adolescente");
        r(2, 13, 2, 20, "Semana de Vida Familiar");
        a(2, 13, "Actividades FESJA por zonas (PM)");
        a(2, 14, "Discípulas creativas online (AM)");
        a(2, 21, "Discípulas creativas online (AM)");
        a(2, 27, "Evaluación de Escuelas Sabáticas y filiales");
        a(2, 28, "Instrucción de tecnologías");
        a(2, 28, "Discípulas creativas online (AM)");
        a(2, 28, "ESCALAD");
        // MARZO
        a(3, 3, "Auditoría Cuautitlán");
        a(3, 4, "Junta de pastores");
        r(3, 5, 3, 6, "Fin de semana familiar");
        a(3, 6, "Día de oración MM");
        a(3, 7, "Discípulas creativas online (AM)");
        r(3, 8, 3, 9, "Gira de la Estatua de Daniel – Ecatepec");
        r(3, 10, 3, 11, "Gira de la Estatua de Daniel – Tecámac");
        a(3, 12, "Gira de la Estatua de Daniel – Tepotzotlán");
        a(3, 14, "Junta de colportores virtual (AM)");
        a(3, 14, "Discípulas creativas online (AM)");
        a(3, 19, "Viaje de los JA a Iztapalapa");
        a(3, 20, "Día Mundial de la Juventud");
        a(3, 20, "Distribución del libro misionero");
        r(3, 20, 3, 27, "Misión Caleb");
        r(3, 21, 3, 27, "Semana de evangelismo “Jesús vive”");
        a(3, 27, "Bienvenido a casa");
        a(3, 28, "Discípulas creativas online (AM)");
        a(3, 28, "ESCALAD y reunión de predicadores JA");
        // ABRIL
        a(4, 3, "Día de ayuno y oración");
        a(4, 4, "Discípulas Creativas MM");
        r(4, 4, 4, 9, "Campañas en CE – oradores JA");
        r(4, 4, 4, 9, "Campañas en CE (Profecías)");
        a(4, 6, "Junta de pastores (evaluación de cada iglesia)");
        a(4, 6, "Auditoría Huehuetoca");
        a(4, 9, "Llegan estudiantes – UM");
        r(4, 10, 4, 17, "Campañas de evangelismo público");
        a(4, 11, "Discípulas Creativas MM");
        a(4, 17, "Día del colportor");
        a(4, 18, "Terminación de discípulas creativas");
        a(4, 18, "Junta de colportores Misión");
        a(4, 18, "ESCALAD");
        a(4, 24, "Despedida estudiantes – UM");
        a(4, 27, "Capacitación de ancianos y esposas");
        r(4, 30, 5, 2, "Bicamporee");
        // MAYO
        a(5, 2, "Discípulos creativos MIyA");
        a(5, 4, "Junta de pastores");
        a(5, 5, "Auditoría Pajaritos");
        a(5, 8, "Programa MM y Esp. Ancianos");
        a(5, 8, "Congreso de nuevos discípulos (PM)");
        a(5, 9, "Discípulos creativos MIyA");
        a(5, 15, "Día Mundial del Aventurero");
        a(5, 16, "Feria de Clubes");
        a(5, 16, "Discípulos creativos MIyA");
        r(5, 21, 6, 23, "40 madrugadas");
        a(5, 22, "Congreso distrital de concilios de Mayordomía");
        a(5, 23, "Junta de colportores online");
        a(5, 23, "Discípulos creativos MIyA");
        a(5, 30, "Discípulos creativos MIyA");
        a(5, 30, "ESCALAD");
        // JUNIO
        r(6, 4, 6, 5, "Conectados");
        a(6, 6, "Impacto de salud");
        a(6, 8, "Auditorías Santa Clara");
        a(6, 9, "Junta de pastores (evaluación de cada iglesia)");
        a(6, 12, "Día de énfasis MM");
        a(6, 12, "Congreso de Matrimonios");
        a(6, 13, "Segundo Picnic MM");
        a(6, 19, "Laboratorio infantil");
        a(6, 20, "Junta de colportores Misión");
        a(6, 23, "Día de viudas");
        r(6, 24, 7, 1, "40 madrugadas (Mexiquense)");
        a(6, 26, "Día Mundial de PCM");
        a(6, 27, "ESCALAD");
        a(6, 27, "Inicia Recolección");
        // JULIO
        a(7, 1, "Junta de pastores");
        a(7, 2, "40 madrugadas");
        a(7, 3, "Día de ayuno y oración");
        a(7, 3, "Finales de Conexión Bíblica distrital");
        r(7, 3, 7, 10, "Semana de Mayordomía");
        a(7, 7, "Auditoría Ecatepec");
        a(7, 10, "Graduación de Cursos Bíblicos (PM)");
        a(7, 11, "Federación de dorcas");
        r(7, 16, 7, 18, "Retiro de colportores");
        a(7, 17, "Programa de gratitud estudiantes");
        a(7, 18, "ESCALAD");
        r(7, 23, 7, 25, "Jornada de salud");
        r(7, 30, 8, 1, "FESJA");
        // AGOSTO
        r(8, 2, 8, 6, "Escuela Bíblica de Vacaciones");
        a(8, 3, "Junta de pastores");
        a(8, 4, "Auditoría Tecámac");
        a(8, 7, "Graduación EBV");
        a(8, 7, "Final de Conexión Bíblica Misión");
        r(8, 9, 8, 13, "Escuela Bíblica de Vacaciones");
        a(8, 14, "Graduación EBV");
        r(8, 14, 8, 21, "Semana del hogar cristiano");
        a(8, 22, "Junta de colportores online");
        a(8, 28, "EnditNow MM");
        a(8, 29, "ESCALAD (PM)");
        // SEPTIEMBRE
        a(9, 1, "Junta de pastores (evaluación de cada iglesia)");
        a(9, 2, "Auditoría Shalom");
        a(9, 4, "Organización de Escuelas Sabáticas y Filiales");
        a(9, 5, "Marcha de la salud – clubes");
        a(9, 8, "Día del adulto mayor");
        r(9, 10, 9, 12, "Final de Conexión Bíblica UMC");
        a(9, 11, "Día de énfasis en MIyA");
        r(9, 12, 9, 17, "Campañas en CE");
        r(9, 12, 9, 17, "Semana de Retos JA");
        a(9, 18, "Día Mundial del Conquistador (AM)");
        r(9, 18, 9, 25, "Campaña pastoral “Jesús por siempre”");
        a(9, 19, "Junta de colportores online");
        a(9, 21, "Auditoría Tepotzotlán");
        a(9, 26, "Día de campo infantil");
        a(9, 26, "ESCALAD");
        // OCTUBRE
        a(10, 2, "Día de ayuno y oración");
        r(10, 2, 10, 8, "Semana de oración MIyA");
        a(10, 2, "GRAN CELEBRACIÓN MEX");
        a(10, 5, "Junta de pastores");
        a(10, 6, "Auditoría Zumpango");
        a(10, 9, "Día del niño adventista");
        a(10, 9, "Día de la familia ministerial");
        r(10, 15, 10, 16, "Fin de semana PCM");
        r(10, 16, 10, 23, "Semana del Esp. Profecía");
        r(10, 22, 10, 23, "Conectados (Mayordomía)");
        // NOVIEMBRE
        a(11, 1, "Operación Bálsamo");
        a(11, 2, "Junta de pastores");
        a(11, 6, "Magna certificación de MIyA, MM, Dorcas y Diaconisas");
        r(11, 9, 11, 11, "Viaje previo al camporee");
        r(11, 12, 11, 15, "Camporee de Guías Mayores");
        a(11, 20, "Niños en riesgo, sin hogar y vulnerables");
        a(11, 20, "Sábado Joven");
        r(11, 27, 11, 28, "Instrucción a dirigentes");
        // DICIEMBRE
        r(12, 4, 12, 11, "Semana de gratitud");
        a(12, 5, "Laboratorio infantil (AM)");
        a(12, 11, "Magna investidura (PM)");

        Collections.sort(ALL, (x, y) -> x.start.compareTo(y.start));
    }

    /** Actividades que se traslapan con el rango [from, to], ordenadas por inicio. */
    public static List<Ev> between(LocalDate from, LocalDate to) {
        List<Ev> l = new ArrayList<>();
        for (Ev e : ALL) if (!e.end.isBefore(from) && !e.start.isAfter(to)) l.add(e);
        return l;
    }

    /** Actividades que empiezan exactamente ese día. */
    public static List<Ev> startingOn(LocalDate d) {
        List<Ev> l = new ArrayList<>();
        for (Ev e : ALL) if (e.start.equals(d)) l.add(e);
        return l;
    }

    public static Ev nextAfter(LocalDate d) {
        for (Ev e : ALL) if (e.start.isAfter(d)) return e;
        return null;
    }
}
