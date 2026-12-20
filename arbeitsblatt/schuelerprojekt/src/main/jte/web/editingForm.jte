@param org.example.ToDo todo

<li id="${todo.id()}" class="editing">
    <input class="edit new-todo"
           autofocus
           value="${todo.text()}"
           name="updated_text_of_new_todo"
           hx-post="${"/todos/" + todo.id() + "/edit"}"
           hx-target="#todoapp"
    >
</li>