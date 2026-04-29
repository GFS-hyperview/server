@param org.example.ToDo todo

<item xmlns="https://hyperview.org/hyperview" key="${String.valueOf(todo.id())}" id="${"todo" + todo.id()}" style="todo-editing">
    <form>
        <text-field name="updated_text_of_new_todo" value="${todo.text()}" style="edit-input">
            <behavior trigger="change" action="replace" target="todoapp" href="${"/todos/" + todo.id() + "/edit"}" verb="post"/>
        </text-field>
    </form>
</item>
