@param org.example.UIState state

<header class="header">
    <h1>todos</h1>
    <form action="/todos/new" method="post">
        <input autofocus class="new-todo" name="text_of_new_todo" placeholder="What needs to be done?">
        <button style="display:none;" type="submit">Add</button>
    </form>
</header>
<main>
    <ul class="todo-list">
        @for (org.example.ToDo todo : state.selectedToDos())
            @template.web.toDo(toDo = todo)
        @endfor
    </ul>
</main>
<footer class="footer">
    <span class="todo-count"><strong>${state.selectedToDos().size()} item left</strong></span>
    <ul class="filters">
        @for(String filter : java.util.List.of("All", "Active", "Completed"))
            @if (state.selectedFilter().equals(filter))
                <li><a class="selected"> ${filter}</a></li>
            @else
                <li><a class="" hx-post="${"/todos/setFilter/" + filter}" hx-target="#todoapp"> ${filter}</a></li>
            @endif
        @endfor
    </ul>
    <button class="clear-completed" hx-post="/todos/clearCompletedToDos" hx-target="#todoapp">Clear completed</button>
</footer>
