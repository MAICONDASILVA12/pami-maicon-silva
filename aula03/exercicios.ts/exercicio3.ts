// Exercício 3: Interfaces e Objetos
interface Livro {
    titulo: string;
    autor: string;
    anoPublicacao: number;
}

const meuLivro: Livro = {
    titulo: 'O Hobbit',
    autor: 'J.R.R. Tolkien',
    anoPublicacao: 1937
};

function exibirLivro(livro: Livro): void {
    console.log(`Título: ${livro.titulo}`);
    console.log(`Autor: ${livro.autor}`);
    console.log(`Ano de Publicação: ${livro.anoPublicacao}`);
}

// Executando a função
exibirLivro(meuLivro);