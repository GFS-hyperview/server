@import org.example.ToDo
@import org.example.Utils
@param ToDo toDo

<li id="${"todo"+toDo.id()}" class="">
    <input class="toggle" type="checkbox" checked="${toDo.completed()}" hx-post="${"/todos/" + toDo.id() + "/update-status"}" hx-target="#todoapp">
    <label hx-get="${"/todos/" + toDo.id() + "/edit"}" hx-target="#todoapp">${toDo.text()}</label>
    <button class="destroy" hx-post="${"/todos/" + toDo.id() + "/delete"}" hx-target="#todoapp"></button>
</li>