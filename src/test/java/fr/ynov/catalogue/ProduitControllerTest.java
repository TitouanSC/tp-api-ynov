package fr.ynov.catalogue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD) // Base remise a zero entre chaque test
class ProduitControllerTest {

    private static final String URL = "/api/v1/produits";
    private static final String NOUVEAU = """
            {"nom":"Webcam HD","reference":"WEBCAM-06","prixUnitaire":39.90,"prixAchat":15.00,"stock":10,"categorie":"video"}
            """;

    @Autowired
    MockMvc mvc;

    @Test
    void listePagineeSansPrixAchat() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.page.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].prixAchat").doesNotExist());
    }

    @Test
    void rechercheParCategorieEtMotCle() throws Exception {
        mvc.perform(get(URL).param("categorie", "ecrans").param("q", "INCURVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].reference").value("ECRAN-04"));
    }

    @Test
    void produitInconnuRenvoie404SansStacktrace() throws Exception {
        mvc.perform(get(URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("Exception"))));
    }

    @Test
    void creationRenvoie201AvecLocation() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(NOUVEAU))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(URL + "/6")))
                .andExpect(jsonPath("$.statut").value("EN_VENTE"))
                .andExpect(jsonPath("$.dateCreation").exists());
    }

    @Test
    void creationInvalideRenvoie400AvecChamps() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"nom":"","reference":"X","prixUnitaire":-1,"prixAchat":1,"stock":-5,"categorie":"a"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.prixUnitaire").exists())
                .andExpect(jsonPath("$.erreurs.stock").exists());
    }

    @Test
    void referenceEnDoubleRenvoie409() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(NOUVEAU.replace("WEBCAM-06", "CLAVIER-01")))
                .andExpect(status().isConflict());
    }

    @Test
    void miseAJourParPut() throws Exception {
        mvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content(NOUVEAU.replace("WEBCAM-06", "CLAVIER-01")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Webcam HD"));
    }

    @Test
    void suppressionRenvoie204puis404() throws Exception {
        mvc.perform(delete(URL + "/1")).andExpect(status().isNoContent());
        mvc.perform(delete(URL + "/1")).andExpect(status().isNotFound());
    }

    @Test
    void getNeSupprimePlus() throws Exception {
        mvc.perform(get("/api/deleteProduit").param("id", "1")).andExpect(status().isNotFound());
        mvc.perform(get(URL + "/1")).andExpect(status().isOk());
    }

    @Test
    void sortieDeStockPuisEpuisement() throws Exception {
        mvc.perform(post(URL + "/4/sorties-stock").contentType(MediaType.APPLICATION_JSON).content("{\"quantite\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0))
                .andExpect(jsonPath("$.statut").value("EPUISE"));
        mvc.perform(post(URL + "/4/sorties-stock").contentType(MediaType.APPLICATION_JSON).content("{\"quantite\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void quantiteNegativeRefusee() throws Exception {
        mvc.perform(post(URL + "/1/sorties-stock").contentType(MediaType.APPLICATION_JSON).content("{\"quantite\":-10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statistiquesSansConfigurationTechnique() throws Exception {
        mvc.perform(get(URL + "/statistiques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreProduits").value(5))
                .andExpect(jsonPath("$.valeurStockAuPrixAchat").value(5835.00))
                .andExpect(content().string(not(containsString("jdbc"))));
    }

    @Test
    void triInconnuRenvoie400() throws Exception {
        mvc.perform(get(URL).param("sort", "prixAchat")).andExpect(status().isBadRequest());
    }
}
