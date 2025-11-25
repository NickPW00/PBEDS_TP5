
import org.example.Item;
import org.example.ItemService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class FuzzTest {

    private final Random random = new Random();
    private final ItemService service = new ItemService();

    private String randomString() {
        int size = random.nextInt(20);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < size; i++) {
            // caracteres aleatórios (ASCII)
            sb.append((char) (32 + random.nextInt(95)));
        }
        return sb.toString().trim();
    }

    @RepeatedTest(500)
    void fuzzCriarItens() {
        String nome = randomString();

        Item item = new Item();
        item.setNome(nome);

        Item criado = service.criar(item);

        assertNotNull(criado);
        assertTrue(criado.getId() > 0);
        assertEquals(nome, criado.getNome());
    }

    @RepeatedTest(500)
    void fuzzAtualizarItens() {
        // cria item inicial
        Item base = new Item();
        base.setNome("inicial");
        Item criado = service.criar(base);

        int id = criado.getId();

        // gera novo valor aleatório
        String novoNome = randomString();

        Item novo = new Item();
        novo.setNome(novoNome);

        Item atualizado = service.atualizar(id, novo);

        assertNotNull(atualizado);
        assertEquals(novoNome, atualizado.getNome());
    }

    @RepeatedTest(500)
    void fuzzDeletarItens() {
        // cria item
        Item base = new Item();
        base.setNome("x");
        Item criado = service.criar(base);

        int id = criado.getId();

        boolean deletado = service.deletar(id);

        assertTrue(deletado);

        // deletar novamente → deve retornar false
        assertFalse(service.deletar(id));

        // buscar deve retornar null
        assertNull(service.buscar(id));
    }

    @Test
    void stressTestGerandoMilOperacoesAleatorias() {
        for (int i = 0; i < 1000; i++) {

            int escolha = random.nextInt(4);

            switch (escolha) {
                case 0 -> { // criar
                    Item novo = new Item();
                    novo.setNome(randomString());
                    Item criado = service.criar(novo);
                    assertNotNull(criado);
                }
                case 1 -> { // atualizar
                    int id = random.nextInt(200) + 1;

                    Item novo = new Item();
                    novo.setNome(randomString());

                    Item atualizado = service.atualizar(id, novo);

                    // atualizar pode retornar null se item não existir → OK
                    if (atualizado != null) {
                        assertEquals(novo.getNome(), atualizado.getNome());
                    }
                }
                case 2 -> { // deletar
                    int id = random.nextInt(200) + 1;
                    service.deletar(id); // não precisa testar retorno
                }
                case 3 -> { // listar
                    assertNotNull(service.listar());
                }
            }
        }
    }
}
