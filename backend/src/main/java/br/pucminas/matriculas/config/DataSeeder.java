package br.pucminas.matriculas.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretario;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretarioRepository;
import br.pucminas.matriculas.service.MatriculaService;

/**
 * Popula o banco com dados de demonstração na primeira execução (quando não há nenhum
 * usuário da secretaria). Desative com SEED_ENABLED=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SecretarioRepository secretarioRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final CurriculoRepository curriculoRepository;
    private final OfertaRepository ofertaRepository;
    private final MatriculaService matriculaService;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public DataSeeder(SecretarioRepository secretarioRepository, ProfessorRepository professorRepository,
            AlunoRepository alunoRepository, DisciplinaRepository disciplinaRepository,
            CursoRepository cursoRepository, CurriculoRepository curriculoRepository,
            OfertaRepository ofertaRepository, MatriculaService matriculaService,
            PasswordEncoder encoder, Clock clock) {
        this.secretarioRepository = secretarioRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.curriculoRepository = curriculoRepository;
        this.ofertaRepository = ofertaRepository;
        this.matriculaService = matriculaService;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        if (secretarioRepository.count() > 0) {
            log.info("Banco já possui dados; carga inicial ignorada.");
            return;
        }
        log.info("Banco vazio: carregando dados de demonstração...");

        secretarioRepository.save(new Secretario("Secretaria Acadêmica", "secretaria@universidade.edu",
                "secretaria", encoder.encode("secretaria123")));

        String senhaProf = encoder.encode("prof123");
        Professor ana = professorRepository.save(new Professor("Ana Beatriz Lima", "ana.lima@universidade.edu",
                "prof.ana", senhaProf, "Computação"));
        Professor carlos = professorRepository.save(new Professor("Carlos Eduardo Souza", "carlos.souza@universidade.edu",
                "prof.carlos", senhaProf, "Engenharia de Software"));
        Professor mariana = professorRepository.save(new Professor("Mariana Costa", "mariana.costa@universidade.edu",
                "prof.mariana", senhaProf, "Sistemas de Informação"));

        Map<String, Disciplina> d = new LinkedHashMap<>();
        for (Disciplina disciplina : List.of(
                new Disciplina("ES101", "Algoritmos e Estruturas de Dados", 4, new BigDecimal("850.00")),
                new Disciplina("ES102", "Programação Modular", 4, new BigDecimal("850.00")),
                new Disciplina("ES103", "Banco de Dados", 4, new BigDecimal("800.00")),
                new Disciplina("ES104", "Engenharia de Requisitos", 2, new BigDecimal("450.00")),
                new Disciplina("ES105", "Desenvolvimento de Aplicações Web", 4, new BigDecimal("850.00")),
                new Disciplina("ES106", "Arquitetura de Software", 4, new BigDecimal("850.00")),
                new Disciplina("ES107", "Redes de Computadores", 2, new BigDecimal("450.00")),
                new Disciplina("ES108", "Inteligência Artificial", 4, new BigDecimal("900.00")),
                new Disciplina("ES109", "Computação Gráfica", 2, new BigDecimal("450.00")))) {
            d.put(disciplina.getCodigo(), disciplinaRepository.save(disciplina));
        }

        Curso es = cursoRepository.save(new Curso("Engenharia de Software", 240,
                List.of(id(d, "ES101"), id(d, "ES102"), id(d, "ES103"), id(d, "ES104"),
                        id(d, "ES105"), id(d, "ES106"), id(d, "ES107"))));
        Curso cc = cursoRepository.save(new Curso("Ciência da Computação", 220,
                List.of(id(d, "ES101"), id(d, "ES102"), id(d, "ES103"), id(d, "ES107"),
                        id(d, "ES108"), id(d, "ES109"))));

        String senhaAluno = encoder.encode("aluno123");
        Aluno lucas = alunoRepository.save(new Aluno("Lucas Martins", "lucas@aluno.edu", "aluno", senhaAluno, "2026001", es.getId()));
        Aluno beatriz = alunoRepository.save(new Aluno("Beatriz Alves", "beatriz@aluno.edu", "beatriz", senhaAluno, "2026002", es.getId()));
        Aluno rafael = alunoRepository.save(new Aluno("Rafael Pereira", "rafael@aluno.edu", "rafael", senhaAluno, "2026003", es.getId()));
        Aluno julia = alunoRepository.save(new Aluno("Júlia Ferreira", "julia@aluno.edu", "julia", senhaAluno, "2026004", es.getId()));
        Aluno pedro = alunoRepository.save(new Aluno("Pedro Henrique Rocha", "pedro@aluno.edu", "pedro", senhaAluno, "2026005", es.getId()));
        Aluno camila = alunoRepository.save(new Aluno("Camila Ribeiro", "camila@aluno.edu", "camila", senhaAluno, "2026006", es.getId()));
        Aluno gabriel = alunoRepository.save(new Aluno("Gabriel Souza", "gabriel@aluno.edu", "gabriel", senhaAluno, "2026007", cc.getId()));
        Aluno larissa = alunoRepository.save(new Aluno("Larissa Mendes", "larissa@aluno.edu", "larissa", senhaAluno, "2026008", cc.getId()));

        LocalDate hoje = LocalDate.now(clock);
        Curriculo curriculo = new Curriculo(proximoSemestre(hoje), new PeriodoMatricula(hoje.minusDays(7), hoje.plusDays(30)));
        curriculo = curriculoRepository.save(curriculo);

        Map<String, Oferta> o = new LinkedHashMap<>();
        Map<String, Professor> professorPorDisciplina = Map.of(
                "ES101", ana, "ES102", carlos, "ES103", mariana, "ES104", carlos, "ES105", carlos,
                "ES106", carlos, "ES107", mariana, "ES108", ana, "ES109", ana);
        for (Disciplina disciplina : d.values()) {
            Professor professor = professorPorDisciplina.get(disciplina.getCodigo());
            o.put(disciplina.getCodigo(), ofertaRepository.save(
                    new Oferta(curriculo.getId(), disciplina.getId(), professor.getId())));
        }

        curriculo.abrirMatriculas();
        curriculoRepository.save(curriculo);

        // Matrículas de exemplo (1ª opções e alternativas), pensadas para a demonstração:
        // - "Banco de Dados" (ES103) fica com 2 alunos: basta o login "aluno" se matricular para ela ficar ativa;
        // - "Engenharia de Requisitos" (ES104) e "Computação Gráfica" (ES109) não atingem 3 alunos e serão
        //   canceladas no encerramento; Camila e Gabriel têm alternativas que substituem essas 1ª opções.
        matricular(beatriz, o, TipoMatricula.OBRIGATORIA, "ES101", "ES102", "ES103", "ES105");
        matricular(beatriz, o, TipoMatricula.OPTATIVA, "ES106");
        matricular(rafael, o, TipoMatricula.OBRIGATORIA, "ES101", "ES102", "ES103", "ES105");
        matricular(julia, o, TipoMatricula.OBRIGATORIA, "ES101", "ES102", "ES105", "ES106");
        matricular(julia, o, TipoMatricula.OPTATIVA, "ES104");
        matricular(pedro, o, TipoMatricula.OBRIGATORIA, "ES102", "ES105", "ES106", "ES107");
        matricular(camila, o, TipoMatricula.OBRIGATORIA, "ES101", "ES105", "ES106", "ES104");
        matricular(camila, o, TipoMatricula.OPTATIVA, "ES107");
        matricular(gabriel, o, TipoMatricula.OBRIGATORIA, "ES108", "ES109", "ES101", "ES107");
        matricular(gabriel, o, TipoMatricula.OPTATIVA, "ES102");
        matricular(larissa, o, TipoMatricula.OBRIGATORIA, "ES108", "ES107", "ES102", "ES101");
        matricular(larissa, o, TipoMatricula.OPTATIVA, "ES109");

        log.info("Dados de demonstração carregados. Currículo {} com matrículas abertas. Aluno de teste sem matrículas: {}",
                curriculo.getSemestre(), lucas.getLogin());
    }

    private void matricular(Aluno aluno, Map<String, Oferta> ofertas, TipoMatricula tipo, String... codigos) {
        for (String codigo : codigos) {
            matriculaService.matricular(aluno.getId(), new MatriculaRequest(ofertas.get(codigo).getId(), tipo));
        }
    }

    private static String id(Map<String, Disciplina> disciplinas, String codigo) {
        return disciplinas.get(codigo).getId();
    }

    /** Semestre seguinte à data atual (as matrículas são para o semestre seguinte). */
    private static String proximoSemestre(LocalDate hoje) {
        return hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1";
    }
}
